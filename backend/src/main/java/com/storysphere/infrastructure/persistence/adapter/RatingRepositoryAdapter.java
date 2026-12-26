package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.RatingSummary;
import com.storysphere.domain.model.RatingUpsert;
import com.storysphere.domain.model.UserRating;
import com.storysphere.domain.repository.RatingRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoIdGenerator;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class RatingRepositoryAdapter implements RatingRepository {

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;

    public RatingRepositoryAdapter(MongoTemplate mongoTemplate, MongoIdGenerator ids) {
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
    }

    @Override
    public Optional<UserRating> findByUserAndBook(Long userId, Long bookId) {
        Document document = mongoTemplate.findOne(ratingQuery(userId, "bookId", bookId), Document.class, "ratings");
        return document == null ? Optional.empty() : Optional.of(toDomain(document));
    }

    @Override
    public Optional<UserRating> findByUserAndMovie(Long userId, Long movieId) {
        Document document = mongoTemplate.findOne(ratingQuery(userId, "movieId", movieId), Document.class, "ratings");
        return document == null ? Optional.empty() : Optional.of(toDomain(document));
    }

    @Override
    public RatingUpsert upsert(Long userId, Long bookId, Long movieId, int score) {
        String field = bookId != null ? "bookId" : "movieId";
        String otherField = bookId != null ? "movieId" : "bookId";
        Long workId = bookId != null ? bookId : movieId;
        long newId = ids.nextId("ratings");
        Instant now = Instant.now();
        Update update = new Update()
                .set("score", score)
                .set("updatedAt", now)
                .set(otherField, null)
                .setOnInsert("_id", newId)
                .setOnInsert("createdAt", now);
        Document document;
        try {
            document = findAndUpsert(ratingQuery(userId, field, workId), update);
        } catch (DuplicateKeyException ex) {
            // Lost the insert race; the row exists now, so this attempt updates it.
            document = findAndUpsert(ratingQuery(userId, field, workId), update);
        }
        return new RatingUpsert(toDomain(document), document.getLong("_id") == newId);
    }

    private Document findAndUpsert(Query query, Update update) {
        return mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true).upsert(true), Document.class, "ratings");
    }

    @Override
    public RatingSummary summarizeBook(Long bookId) {
        return summarize("bookId", bookId);
    }

    @Override
    public RatingSummary summarizeMovie(Long movieId) {
        return summarize("movieId", movieId);
    }

    @Override
    public boolean bookExists(Long bookId) {
        return mongoTemplate.exists(new Query(Criteria.where("_id").is(bookId)), "books");
    }

    @Override
    public boolean movieExists(Long movieId) {
        return mongoTemplate.exists(new Query(Criteria.where("_id").is(movieId)), "movies");
    }

    private RatingSummary summarize(String field, Long workId) {
        List<Document> ratings = mongoTemplate.find(
                new Query(Criteria.where(field).is(workId)),
                Document.class,
                "ratings");
        if (ratings.isEmpty()) return RatingSummary.empty();
        double avg = ratings.stream().mapToInt(r -> r.getInteger("score")).average().orElse(0);
        return new RatingSummary(Math.round(avg * 10.0) / 10.0, ratings.size());
    }

    private UserRating toDomain(Document document) {
        return new UserRating(
                document.getLong("_id"),
                document.getLong("userId"),
                document.get("bookId") == null ? null : document.getLong("bookId"),
                document.get("movieId") == null ? null : document.getLong("movieId"),
                document.getInteger("score"),
                toInstant(document.get("createdAt")),
                toInstant(document.get("updatedAt")));
    }

    private Query ratingQuery(Long userId, String field, Long workId) {
        return new Query(Criteria.where("userId").is(userId).and(field).is(workId));
    }

    private Instant toInstant(Object value) {
        if (value instanceof Instant instant) return instant;
        if (value instanceof java.util.Date date) return date.toInstant();
        return null;
    }
}
