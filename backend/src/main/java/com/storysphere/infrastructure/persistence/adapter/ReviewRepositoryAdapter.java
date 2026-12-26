package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.exception.DuplicateResourceException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.ReviewComment;
import com.storysphere.domain.model.ReviewDetail;
import com.storysphere.domain.repository.ReviewRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoIdGenerator;
import com.storysphere.infrastructure.persistence.mongo.MongoTransactionRunner;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class ReviewRepositoryAdapter implements ReviewRepository {

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;

    private final MongoTransactionRunner transactions;

    public ReviewRepositoryAdapter(MongoTemplate mongoTemplate, MongoIdGenerator ids,
                                   MongoTransactionRunner transactions) {
        this.transactions = transactions;
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
    }

    @Override
    public Optional<ReviewDetail> findById(Long reviewId, Long viewerUserId) {
        Document review = mongoTemplate.findById(reviewId, Document.class, "reviews");
        return review == null || !review.getBoolean("published", false)
                ? Optional.empty()
                : Optional.of(mapReview(review, viewerUserId));
    }

    @Override
    public List<ReviewDetail> findByBook(Long bookId, Long viewerUserId) {
        return findWorkReviews("bookId", bookId, viewerUserId);
    }

    @Override
    public List<ReviewDetail> findByMovie(Long movieId, Long viewerUserId) {
        return findWorkReviews("movieId", movieId, viewerUserId);
    }

    @Override
    public Optional<ReviewDetail> findByUserAndBook(Long userId, Long bookId, Long viewerUserId) {
        Document review = mongoTemplate.findOne(
                new Query(Criteria.where("userId").is(userId).and("bookId").is(bookId)),
                Document.class, "reviews");
        return review == null ? Optional.empty() : Optional.of(mapReview(review, viewerUserId));
    }

    @Override
    public Optional<ReviewDetail> findByUserAndMovie(Long userId, Long movieId, Long viewerUserId) {
        Document review = mongoTemplate.findOne(
                new Query(Criteria.where("userId").is(userId).and("movieId").is(movieId)),
                Document.class, "reviews");
        return review == null ? Optional.empty() : Optional.of(mapReview(review, viewerUserId));
    }

    @Override
    public ReviewDetail create(Long userId, Long bookId, Long movieId, Long ratingId, String title, String body, boolean containsSpoilers) {
        Instant now = Instant.now();
        Document review = new Document("_id", ids.nextId("reviews"))
                .append("userId", userId).append("bookId", bookId).append("movieId", movieId)
                .append("ratingId", ratingId).append("title", title).append("body", body)
                .append("containsSpoilers", containsSpoilers).append("published", true)
                .append("createdAt", now).append("updatedAt", now);
        try {
            mongoTemplate.insert(review, "reviews");
        } catch (DuplicateKeyException ex) {
            throw new DuplicateResourceException("You already reviewed this work. Edit your existing review instead.");
        }
        return mapReview(review, userId);
    }

    @Override
    public ReviewDetail update(Long reviewId, String title, String body, boolean containsSpoilers, Long ratingId) {
        // Never upsert: saving a stale copy would bring back a review deleted in the meantime.
        Document review = mongoTemplate.findAndModify(
                new Query(Criteria.where("_id").is(reviewId)),
                new Update().set("title", title).set("body", body).set("containsSpoilers", containsSpoilers)
                        .set("ratingId", ratingId).set("updatedAt", Instant.now()),
                FindAndModifyOptions.options().returnNew(true), Document.class, "reviews");
        if (review == null) throw new ResourceNotFoundException("Review not found: " + reviewId);
        // Only the author can update, so likedByMe is evaluated for the author.
        return mapReview(review, review.getLong("userId"));
    }

    @Override
    public void delete(Long reviewId) {
        transactions.run(() -> {
            mongoTemplate.remove(new Query(Criteria.where("_id").is(reviewId)), "reviews");
            mongoTemplate.remove(new Query(Criteria.where("reviewId").is(reviewId)), "review_likes");
            mongoTemplate.remove(new Query(Criteria.where("reviewId").is(reviewId)), "review_comments");
        });
    }

    @Override
    public boolean bookExists(Long bookId) {
        return mongoTemplate.exists(new Query(Criteria.where("_id").is(bookId)), "books");
    }

    @Override
    public boolean movieExists(Long movieId) {
        return mongoTemplate.exists(new Query(Criteria.where("_id").is(movieId)), "movies");
    }

    @Override
    public Optional<Long> findRatingId(Long userId, Long bookId, Long movieId) {
        Criteria criteria = Criteria.where("userId").is(userId);
        criteria = bookId != null ? criteria.and("bookId").is(bookId) : criteria.and("movieId").is(movieId);
        Document rating = mongoTemplate.findOne(new Query(criteria), Document.class, "ratings");
        return rating == null ? Optional.empty() : Optional.of(rating.getLong("_id"));
    }

    @Override
    public boolean likeExists(Long reviewId, Long userId) {
        return mongoTemplate.exists(new Query(Criteria.where("reviewId").is(reviewId).and("userId").is(userId)), "review_likes");
    }

    @Override
    public void addLike(Long reviewId, Long userId) {
        long likeId = ids.nextId("review_likes");
        transactions.run(() -> {
            lockReview(reviewId);
            mongoTemplate.upsert(
                    new Query(Criteria.where("reviewId").is(reviewId).and("userId").is(userId)),
                    new Update().setOnInsert("_id", likeId).setOnInsert("createdAt", Instant.now()),
                    "review_likes");
        });
    }

    @Override
    public void removeLike(Long reviewId, Long userId) {
        mongoTemplate.remove(new Query(Criteria.where("reviewId").is(reviewId).and("userId").is(userId)), "review_likes");
    }

    @Override
    public List<ReviewComment> findComments(Long reviewId) {
        Query query = new Query(Criteria.where("reviewId").is(reviewId)).with(Sort.by("createdAt").ascending());
        return mongoTemplate.find(query, Document.class, "review_comments").stream().map(this::mapComment).toList();
    }

    @Override
    public ReviewComment addComment(Long reviewId, Long userId, String body) {
        Instant now = Instant.now();
        Document comment = new Document("_id", ids.nextId("review_comments"))
                .append("reviewId", reviewId).append("userId", userId).append("body", body)
                .append("createdAt", now).append("updatedAt", now);
        transactions.run(() -> {
            lockReview(reviewId);
            mongoTemplate.insert(comment, "review_comments");
        });
        return mapComment(comment);
    }

    @Override
    public Optional<ReviewComment> findCommentById(Long commentId) {
        Document comment = mongoTemplate.findById(commentId, Document.class, "review_comments");
        return comment == null ? Optional.empty() : Optional.of(mapComment(comment));
    }

    @Override
    public ReviewComment updateComment(Long commentId, String body) {
        Document comment = mongoTemplate.findAndModify(
                new Query(Criteria.where("_id").is(commentId)),
                new Update().set("body", body).set("updatedAt", Instant.now()),
                FindAndModifyOptions.options().returnNew(true), Document.class, "review_comments");
        if (comment == null) throw new ResourceNotFoundException("Comment not found: " + commentId);
        return mapComment(comment);
    }

    @Override
    public void deleteComment(Long commentId) {
        mongoTemplate.remove(new Query(Criteria.where("_id").is(commentId)), "review_comments");
    }

    /**
     * Writes to the parent review inside the current transaction. A concurrent delete then
     * conflicts with this write, so a like or comment can never outlive its review.
     */
    private void lockReview(Long reviewId) {
        long matched = mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(reviewId).and("published").is(true)),
                new Update().inc("engagementRevision", 1), "reviews").getMatchedCount();
        if (matched == 0) throw new ResourceNotFoundException("Review not found: " + reviewId);
    }

    private List<ReviewDetail> findWorkReviews(String field, Long workId, Long viewerUserId) {
        Query query = new Query(Criteria.where(field).is(workId).and("published").is(true))
                .with(Sort.by("createdAt").ascending());
        return mongoTemplate.find(query, Document.class, "reviews").stream()
                .map(review -> mapReview(review, viewerUserId)).toList();
    }

    private ReviewDetail mapReview(Document review, Long viewerUserId) {
        Document user = mongoTemplate.findById(review.getLong("userId"), Document.class, "users");
        String reviewer = user == null ? "Unknown"
                : Optional.ofNullable(user.getString("displayName")).orElse(user.getString("username"));
        Long ratingId = review.get("ratingId") == null ? null : review.getLong("ratingId");
        Integer linkedScore = null;
        if (ratingId != null) {
            Document rating = mongoTemplate.findById(ratingId, Document.class, "ratings");
            if (rating != null) linkedScore = rating.getInteger("score");
        }
        long likeCount = mongoTemplate.count(new Query(Criteria.where("reviewId").is(review.getLong("_id"))), "review_likes");
        boolean likedByMe = viewerUserId != null && likeExists(review.getLong("_id"), viewerUserId);
        return new ReviewDetail(review.getLong("_id"), review.getLong("userId"), reviewer,
                review.get("bookId") == null ? null : review.getLong("bookId"),
                review.get("movieId") == null ? null : review.getLong("movieId"),
                review.getString("title"), review.getString("body"),
                review.getBoolean("containsSpoilers", false), linkedScore, likeCount, likedByMe,
                findComments(review.getLong("_id")), toInstant(review.get("createdAt")), toInstant(review.get("updatedAt")));
    }

    private ReviewComment mapComment(Document comment) {
        Document user = mongoTemplate.findById(comment.getLong("userId"), Document.class, "users");
        String name = user == null ? "Unknown"
                : Optional.ofNullable(user.getString("displayName")).orElse(user.getString("username"));
        return new ReviewComment(comment.getLong("_id"), comment.getLong("reviewId"), comment.getLong("userId"),
                name, comment.getString("body"), toInstant(comment.get("createdAt")), toInstant(comment.get("updatedAt")));
    }

    private Instant toInstant(Object value) {
        if (value instanceof Instant instant) return instant;
        if (value instanceof java.util.Date date) return date.toInstant();
        return null;
    }
}
