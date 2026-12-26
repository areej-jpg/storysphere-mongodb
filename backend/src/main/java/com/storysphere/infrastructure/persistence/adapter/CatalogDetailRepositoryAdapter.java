package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.*;
import com.storysphere.domain.repository.CatalogDetailRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;

@Component
public class CatalogDetailRepositoryAdapter implements CatalogDetailRepository {

    private final MongoTemplate mongoTemplate;

    public CatalogDetailRepositoryAdapter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Optional<BookDetail> findBookDetail(Long bookId) {
        Document book = mongoTemplate.findById(bookId, Document.class, "books");
        if (book == null) return Optional.empty();
        return Optional.of(new BookDetail(
                bookId, book.getString("title"), book.getString("subtitle"), book.getString("synopsis"),
                book.getString("coverImageUrl"), book.getInteger("publicationYear"), book.getString("publisher"),
                personCredits(book, "authorIds", "authors"),
                genreLabels(book, "genreIds"),
                ratingSummary("bookId", bookId),
                workReviews("bookId", bookId),
                bookAdaptations(bookId, true),
                relatedBooks(bookId)));
    }

    @Override
    public Optional<MovieDetail> findMovieDetail(Long movieId) {
        Document movie = mongoTemplate.findById(movieId, Document.class, "movies");
        if (movie == null) return Optional.empty();
        return Optional.of(new MovieDetail(
                movieId, movie.getString("title"), movie.getString("originalTitle"), movie.getString("synopsis"),
                movie.getString("posterImageUrl"), movie.getInteger("releaseYear"), movie.getInteger("runtimeMinutes"),
                personCredits(movie, "directorIds", "directors"),
                genreLabels(movie, "genreIds"),
                ratingSummary("movieId", movieId),
                workReviews("movieId", movieId),
                movieAdaptations(movieId),
                relatedMovies(movieId)));
    }

    private List<PersonCredit> personCredits(Document work, String field, String collection) {
        List<Long> ids = documentIds(work, field);
        List<PersonCredit> result = new ArrayList<>();
        for (Long id : ids) {
            Document person = mongoTemplate.findById(id, Document.class, collection);
            if (person != null) result.add(new PersonCredit(id, person.getString("fullName")));
        }
        return result;
    }

    private List<GenreLabel> genreLabels(Document work, String field) {
        List<GenreLabel> result = new ArrayList<>();
        for (Long id : documentIds(work, field)) {
            Document genre = mongoTemplate.findById(id, Document.class, "genres");
            if (genre != null) result.add(new GenreLabel(id, genre.getString("name")));
        }
        return result;
    }

    private List<Long> documentIds(Document document, String field) {
        Object value = document.get(field);
        if (!(value instanceof List<?> list)) return List.of();
        List<Long> ids = new ArrayList<>();
        for (Object item : list) if (item instanceof Number number) ids.add(number.longValue());
        return ids;
    }

    private RatingSummary ratingSummary(String field, Long workId) {
        List<Document> ratings = mongoTemplate.find(new Query(Criteria.where(field).is(workId)), Document.class, "ratings");
        if (ratings.isEmpty()) return RatingSummary.empty();
        double avg = ratings.stream().mapToInt(r -> r.getInteger("score")).average().orElse(0);
        return new RatingSummary(Math.round(avg * 10.0) / 10.0, ratings.size());
    }

    private List<ReviewItem> workReviews(String field, Long workId) {
        Query query = new Query(Criteria.where(field).is(workId).and("published").is(true))
                .with(org.springframework.data.domain.Sort.by("createdAt").descending());
        List<ReviewItem> result = new ArrayList<>();
        for (Document review : mongoTemplate.find(query, Document.class, "reviews")) {
            Document user = mongoTemplate.findById(review.getLong("userId"), Document.class, "users");
            String reviewer = user == null ? "Unknown" : Optional.ofNullable(user.getString("displayName")).orElse(user.getString("username"));
            Integer score = review.get("ratingId") != null
                    ? Optional.ofNullable(mongoTemplate.findById(review.getLong("ratingId"), Document.class, "ratings"))
                            .map(r -> r.getInteger("score")).orElse(null)
                    : null;
            result.add(new ReviewItem(review.getLong("_id"), reviewer, review.getString("title"), review.getString("body"),
                    score, toInstant(review.get("createdAt"))));
        }
        return result;
    }

    private List<AdaptationRef> bookAdaptations(Long bookId, boolean fromBook) {
        Query query = new Query(Criteria.where(fromBook ? "bookId" : "movieId").is(fromBook ? bookId : bookId));
        List<AdaptationRef> result = new ArrayList<>();
        for (Document adaptation : mongoTemplate.find(query, Document.class, "adaptations")) {
            Long bId = adaptation.getLong("bookId");
            Long mId = adaptation.getLong("movieId");
            Document book = mongoTemplate.findById(bId, Document.class, "books");
            Document movie = mongoTemplate.findById(mId, Document.class, "movies");
            if (book != null && movie != null) {
                result.add(new AdaptationRef(adaptation.getLong("_id"), bId, book.getString("title"),
                        book.getString("coverImageUrl"), book.getInteger("publicationYear"), mId, movie.getString("title"),
                        movie.getString("posterImageUrl"), movie.getInteger("releaseYear"),
                        adaptation.getString("adaptationType"), adaptation.getString("fidelityNotes"),
                        adaptation.getInteger("adaptedYear")));
            }
        }
        return result;
    }

    private List<AdaptationRef> movieAdaptations(Long movieId) {
        return new ArrayList<>(bookAdaptations(movieId, false));
    }

    private List<RelatedWork> relatedBooks(Long bookId) {
        Document source = mongoTemplate.findById(bookId, Document.class, "books");
        List<Long> genreIds = source == null ? List.of() : documentIds(source, "genreIds");
        List<RelatedWork> result = new ArrayList<>();
        for (Document book : mongoTemplate.find(new Query(Criteria.where("_id").ne(bookId)), Document.class, "books")) {
            long overlap = documentIds(book, "genreIds").stream().filter(genreIds::contains).count();
            result.add(new RelatedWork(book.getLong("_id"), "BOOK", book.getString("title"),
                    book.getString("coverImageUrl"), book.getInteger("publicationYear")));
        }
        result.sort(Comparator.comparing((RelatedWork r) -> r.title()));
        return result.stream().limit(8).toList();
    }

    private List<RelatedWork> relatedMovies(Long movieId) {
        Document source = mongoTemplate.findById(movieId, Document.class, "movies");
        List<Long> genreIds = source == null ? List.of() : documentIds(source, "genreIds");
        List<RelatedWork> result = new ArrayList<>();
        for (Document movie : mongoTemplate.find(new Query(Criteria.where("_id").ne(movieId)), Document.class, "movies")) {
            long overlap = documentIds(movie, "genreIds").stream().filter(genreIds::contains).count();
            result.add(new RelatedWork(movie.getLong("_id"), "MOVIE", movie.getString("title"),
                    movie.getString("posterImageUrl"), movie.getInteger("releaseYear")));
        }
        result.sort(Comparator.comparing((RelatedWork r) -> r.title()));
        return result.stream().limit(8).toList();
    }

    private Instant toInstant(Object value) {
        if (value instanceof Instant instant) return instant;
        if (value instanceof java.util.Date date) return date.toInstant();
        return null;
    }
}
