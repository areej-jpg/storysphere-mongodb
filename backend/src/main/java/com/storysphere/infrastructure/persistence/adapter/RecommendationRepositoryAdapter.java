package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.RecommendationItem;
import com.storysphere.domain.repository.RecommendationRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RecommendationRepositoryAdapter implements RecommendationRepository {

    private static final int MIN_SCORE = 4;
    private final MongoTemplate mongoTemplate;

    public RecommendationRepositoryAdapter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<RecommendationItem> findBySharedGenres(Long userId, int limit) {
        Set<Long> likedGenres = new HashSet<>();
        Set<Long> ratedBooks = ratedWorks(userId, "bookId");
        Set<Long> ratedMovies = ratedWorks(userId, "movieId");
        for (Document rating : highRatings(userId)) {
            if (rating.get("bookId") != null) addGenres(likedGenres, "books", rating.getLong("bookId"), "genreIds");
            if (rating.get("movieId") != null) addGenres(likedGenres, "movies", rating.getLong("movieId"), "genreIds");
        }
        return merge(
                genreRecommendations("books", "BOOK", "coverImageUrl", "publicationYear", likedGenres, ratedBooks,
                        "Matches genres you rate highly", "GENRE"),
                genreRecommendations("movies", "MOVIE", "posterImageUrl", "releaseYear", likedGenres, ratedMovies,
                        "Matches genres you rate highly", "GENRE"),
                limit);
    }

    @Override
    public List<RecommendationItem> findByFavoriteAuthors(Long userId, int limit) {
        Set<Long> likedAuthors = new HashSet<>();
        Set<Long> rated = ratedWorks(userId, "bookId");
        for (Document rating : highRatings(userId)) {
            if (rating.get("bookId") != null) addGenres(likedAuthors, "books", rating.getLong("bookId"), "authorIds");
        }
        return personRecommendations("books", "BOOK", "coverImageUrl", "publicationYear", likedAuthors, rated,
                "From authors you love", "AUTHOR").stream().limit(limit).toList();
    }

    @Override
    public List<RecommendationItem> findByFavoriteDirectors(Long userId, int limit) {
        Set<Long> likedDirectors = new HashSet<>();
        Set<Long> rated = ratedWorks(userId, "movieId");
        for (Document rating : highRatings(userId)) {
            if (rating.get("movieId") != null) addGenres(likedDirectors, "movies", rating.getLong("movieId"), "directorIds");
        }
        return personRecommendations("movies", "MOVIE", "posterImageUrl", "releaseYear", likedDirectors, rated,
                "From directors you love", "DIRECTOR").stream().limit(limit).toList();
    }

    @Override
    public List<RecommendationItem> findFromSimilarUsers(Long userId, int limit) {
        Set<Long> mine = ratedWorks(userId, "bookId");
        mine.addAll(ratedWorks(userId, "movieId"));
        List<RecommendationItem> items = new ArrayList<>();
        for (Document rating : mongoTemplate.find(new Query(Criteria.where("userId").ne(userId).and("score").gte(MIN_SCORE)), Document.class, "ratings")) {
            if (rating.get("bookId") != null) items.addAll(singleRecommendations("books", "BOOK", "coverImageUrl", "publicationYear",
                    rating.getLong("bookId"), mine, "Liked by readers with similar taste", "SIMILAR_USERS"));
            if (rating.get("movieId") != null) items.addAll(singleRecommendations("movies", "MOVIE", "posterImageUrl", "releaseYear",
                    rating.getLong("movieId"), mine, "Liked by viewers with similar taste", "SIMILAR_USERS"));
        }
        return merge(items, List.of(), limit);
    }

    @Override
    public List<RecommendationItem> findPopularFallback(Long userId, int limit) {
        Set<Long> ratedBooks = ratedWorks(userId, "bookId");
        Set<Long> ratedMovies = ratedWorks(userId, "movieId");
        List<RecommendationItem> books = popular("books", "BOOK", "coverImageUrl", "publicationYear", ratedBooks,
                "Popular with StorySphere readers", "POPULAR");
        List<RecommendationItem> movies = popular("movies", "MOVIE", "posterImageUrl", "releaseYear", ratedMovies,
                "Popular with StorySphere viewers", "POPULAR");
        return merge(books, movies, limit);
    }

    @Override
    public long countUserRatings(Long userId) {
        return mongoTemplate.count(new Query(Criteria.where("userId").is(userId)), "ratings");
    }

    private List<Document> highRatings(Long userId) {
        return mongoTemplate.find(new Query(Criteria.where("userId").is(userId).and("score").gte(MIN_SCORE)), Document.class, "ratings");
    }

    private Set<Long> ratedWorks(Long userId, String field) {
        Set<Long> result = new HashSet<>();
        for (Document rating : mongoTemplate.find(new Query(Criteria.where("userId").is(userId).and(field).exists(true)), Document.class, "ratings")) {
            if (rating.get(field) != null) result.add(rating.getLong(field));
        }
        return result;
    }

    private void addGenres(Set<Long> target, String collection, Long workId, String field) {
        Document work = mongoTemplate.findById(workId, Document.class, collection);
        if (work != null) documentIds(work, field).forEach(target::add);
    }

    private List<RecommendationItem> genreRecommendations(String collection, String kind, String imageField, String yearField,
                                                          Set<Long> liked, Set<Long> rated, String reason, String strategy) {
        List<RecommendationItem> result = new ArrayList<>();
        for (Document work : mongoTemplate.findAll(Document.class, collection)) {
            Long id = work.getLong("_id");
            if (rated.contains(id)) continue;
            long overlap = documentIds(work, "genreIds").stream().filter(liked::contains).count();
            if (overlap > 0) result.add(mapItem(work, kind, imageField, yearField, reason, strategy, overlap * 2.0 + popularity(collection, kind, id)));
        }
        result.sort(Comparator.comparing((RecommendationItem i) -> i.score()).reversed());
        return result;
    }

    private List<RecommendationItem> personRecommendations(String collection, String kind, String imageField, String yearField,
                                                           Set<Long> liked, Set<Long> rated, String reason, String strategy) {
        List<RecommendationItem> result = new ArrayList<>();
        String field = kind.equals("BOOK") ? "authorIds" : "directorIds";
        for (Document work : mongoTemplate.findAll(Document.class, collection)) {
            Long id = work.getLong("_id");
            if (rated.contains(id)) continue;
            long overlap = documentIds(work, field).stream().filter(liked::contains).count();
            if (overlap > 0) result.add(mapItem(work, kind, imageField, yearField, reason, strategy, overlap * 3.0 + popularity(collection, kind, id)));
        }
        result.sort(Comparator.comparing((RecommendationItem i) -> i.score()).reversed());
        return result;
    }

    private List<RecommendationItem> singleRecommendations(String collection, String kind, String imageField, String yearField,
                                                           Long workId, Set<Long> mine, String reason, String strategy) {
        if (mine.contains(workId)) return List.of();
        Document work = mongoTemplate.findById(workId, Document.class, collection);
        return work == null ? List.of() : List.of(mapItem(work, kind, imageField, yearField, reason, strategy, 4.0));
    }

    private List<RecommendationItem> popular(String collection, String kind, String imageField, String yearField,
                                              Set<Long> rated, String reason, String strategy) {
        List<RecommendationItem> result = new ArrayList<>();
        for (Document work : mongoTemplate.findAll(Document.class, collection)) {
            Long id = work.getLong("_id");
            if (!rated.contains(id)) result.add(mapItem(work, kind, imageField, yearField, reason, strategy, popularity(collection, kind, id)));
        }
        result.sort(Comparator.comparing((RecommendationItem i) -> i.score()).reversed());
        return result;
    }

    private double popularity(String collection, String kind, Long workId) {
        String field = kind.equals("BOOK") ? "bookId" : "movieId";
        List<Document> ratings = mongoTemplate.find(new Query(Criteria.where(field).is(workId)), Document.class, "ratings");
        return ratings.isEmpty() ? 0 : ratings.stream().mapToInt(r -> r.getInteger("score")).average().orElse(0);
    }

    private RecommendationItem mapItem(Document work, String kind, String imageField, String yearField,
                                       String reason, String strategy, double score) {
        return new RecommendationItem(work.getLong("_id"), kind, work.getString("title"), work.getString(imageField),
                work.getInteger(yearField), reason, strategy, score);
    }

    private List<Long> documentIds(Document document, String field) {
        Object value = document.get(field);
        if (!(value instanceof List<?> list)) return List.of();
        List<Long> ids = new ArrayList<>();
        for (Object item : list) if (item instanceof Number number) ids.add(number.longValue());
        return ids;
    }

    private List<RecommendationItem> merge(List<RecommendationItem> a, List<RecommendationItem> b, int limit) {
        return java.util.stream.Stream.concat(a.stream(), b.stream())
                .sorted(Comparator.comparing((RecommendationItem i) -> i.score()).reversed()).distinct().limit(limit).toList();
    }
}
