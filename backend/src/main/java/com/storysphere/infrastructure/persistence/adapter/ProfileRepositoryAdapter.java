package com.storysphere.infrastructure.persistence.adapter;

import com.storysphere.domain.model.*;
import com.storysphere.domain.repository.ProfileRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoIdGenerator;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

@Repository
public class ProfileRepositoryAdapter implements ProfileRepository {

    private final MongoTemplate mongoTemplate;
    private final MongoIdGenerator ids;

    public ProfileRepositoryAdapter(MongoTemplate mongoTemplate, MongoIdGenerator ids) {
        this.mongoTemplate = mongoTemplate;
        this.ids = ids;
    }

    @Override
    public Optional<UserProfileIdentity> findIdentity(Long userId) {
        Document user = mongoTemplate.findById(userId, Document.class, "users");
        if (user == null || !user.getBoolean("active", true)) return Optional.empty();
        return Optional.of(new UserProfileIdentity(userId, user.getString("username"), user.getString("displayName"),
                user.getString("bio"), user.getString("avatarUrl")));
    }

    @Override
    public List<GenreRef> findFavoriteGenres(Long userId) {
        Document user = mongoTemplate.findById(userId, Document.class, "users");
        List<Long> ids = documentIds(user, "favoriteGenreIds");
        List<GenreRef> result = new ArrayList<>();
        for (Long genreId : ids) {
            Document genre = mongoTemplate.findById(genreId, Document.class, "genres");
            if (genre != null) result.add(new GenreRef(genreId, genre.getString("name")));
        }
        return result;
    }

    @Override
    public ProfileStats findStats(Long userId, boolean includePrivateLists) {
        long booksRated = mongoTemplate.count(new Query(Criteria.where("userId").is(userId).and("bookId").ne(null)), "ratings");
        long moviesRated = mongoTemplate.count(new Query(Criteria.where("userId").is(userId).and("movieId").ne(null).and("bookId").is(null)), "ratings");
        long reviewsWritten = mongoTemplate.count(new Query(Criteria.where("userId").is(userId).and("published").is(true)), "reviews");
        Criteria libraryCriteria = Criteria.where("userId").is(userId);
        if (!includePrivateLists) libraryCriteria.and("isPublic").is(true);
        long lists = mongoTemplate.count(new Query(libraryCriteria), "libraries");
        long followers = mongoTemplate.count(new Query(Criteria.where("followingId").is(userId)), "user_follows");
        long following = mongoTemplate.count(new Query(Criteria.where("followerId").is(userId)), "user_follows");
        return new ProfileStats(booksRated, moviesRated, reviewsWritten, lists, followers, following);
    }

    @Override
    public List<SphereNodeRef> findSphereNodes(Long userId, int limit) {
        Set<Long> ratedBooks = new HashSet<>();
        Set<Long> ratedMovies = new HashSet<>();
        for (Document rating : mongoTemplate.find(new Query(Criteria.where("userId").is(userId).and("score").gte(4)), Document.class, "ratings")) {
            if (rating.get("bookId") != null) ratedBooks.add(rating.getLong("bookId"));
            if (rating.get("movieId") != null) ratedMovies.add(rating.getLong("movieId"));
        }
        List<Document> reviewed = mongoTemplate.find(new Query(Criteria.where("userId").is(userId).and("published").is(true)), Document.class, "reviews");
        for (Document review : reviewed) {
            if (review.get("bookId") != null) ratedBooks.add(review.getLong("bookId"));
            if (review.get("movieId") != null) ratedMovies.add(review.getLong("movieId"));
        }
        List<SphereNodeRef> nodes = new ArrayList<>();
        for (Long id : ratedBooks) {
            Document book = mongoTemplate.findById(id, Document.class, "books");
            if (book != null) nodes.add(new SphereNodeRef(id, "BOOK", book.getString("title"), firstPerson(book, "authorIds", "authors"),
                    book.getString("synopsis"), book.getString("coverImageUrl")));
        }
        for (Long id : ratedMovies) {
            Document movie = mongoTemplate.findById(id, Document.class, "movies");
            if (movie != null) nodes.add(new SphereNodeRef(id, "MOVIE", movie.getString("title"), firstPerson(movie, "directorIds", "directors"),
                    movie.getString("synopsis"), movie.getString("posterImageUrl")));
        }
        return nodes.stream().limit(limit).toList();
    }

    @Override
    public List<RecentReviewRef> findRecentReviews(Long userId, int limit) {
        Query query = new Query(Criteria.where("userId").is(userId).and("published").is(true))
                .with(Sort.by("createdAt").descending()).limit(limit);
        List<RecentReviewRef> result = new ArrayList<>();
        for (Document review : mongoTemplate.find(query, Document.class, "reviews")) {
            if (review.get("bookId") != null) {
                Document book = mongoTemplate.findById(review.getLong("bookId"), Document.class, "books");
                result.add(new RecentReviewRef(review.getLong("_id"), review.getLong("bookId"), "BOOK",
                        book == null ? null : book.getString("title"), book == null ? null : book.getString("coverImageUrl"),
                        review.getString("title"), review.getString("body"), toInstant(review.get("createdAt"))));
            } else if (review.get("movieId") != null) {
                Document movie = mongoTemplate.findById(review.getLong("movieId"), Document.class, "movies");
                result.add(new RecentReviewRef(review.getLong("_id"), review.getLong("movieId"), "MOVIE",
                        movie == null ? null : movie.getString("title"), movie == null ? null : movie.getString("posterImageUrl"),
                        review.getString("title"), review.getString("body"), toInstant(review.get("createdAt"))));
            }
        }
        return result;
    }

    @Override
    public List<ProfileUserRef> findFollowers(Long userId, int limit) {
        List<Document> follows = mongoTemplate.find(new Query(Criteria.where("followingId").is(userId))
                .with(Sort.by("createdAt").descending()).limit(limit), Document.class, "user_follows");
        return follows.stream().map(f -> profileUser(f.getLong("followerId"))).filter(Objects::nonNull).toList();
    }

    @Override
    public List<ProfileUserRef> findFollowing(Long userId, int limit) {
        List<Document> follows = mongoTemplate.find(new Query(Criteria.where("followerId").is(userId))
                .with(Sort.by("createdAt").descending()).limit(limit), Document.class, "user_follows");
        return follows.stream().map(f -> profileUser(f.getLong("followingId"))).filter(Objects::nonNull).toList();
    }

    @Override
    public List<LibrarySummary> findLibraries(Long userId, boolean includePrivate) {
        Criteria criteria = Criteria.where("userId").is(userId);
        if (!includePrivate) criteria.and("isPublic").is(true);
        List<LibrarySummary> result = new ArrayList<>();
        for (Document library : mongoTemplate.find(new Query(criteria).with(Sort.by("name").ascending()), Document.class, "libraries")) {
            Long libraryId = library.getLong("_id");
            List<Document> items = mongoTemplate.find(new Query(Criteria.where("libraryId").is(libraryId))
                    .with(Sort.by("addedAt").descending()).limit(4), Document.class, "library_items");
            List<LibraryItemPreview> previews = new ArrayList<>();
            for (Document item : items) {
                if (item.get("bookId") != null) {
                    Document book = mongoTemplate.findById(item.getLong("bookId"), Document.class, "books");
                    if (book != null) previews.add(new LibraryItemPreview(item.getLong("bookId"), "BOOK", book.getString("title"), book.getString("coverImageUrl")));
                } else if (item.get("movieId") != null) {
                    Document movie = mongoTemplate.findById(item.getLong("movieId"), Document.class, "movies");
                    if (movie != null) previews.add(new LibraryItemPreview(item.getLong("movieId"), "MOVIE", movie.getString("title"), movie.getString("posterImageUrl")));
                }
            }
            long count = mongoTemplate.count(new Query(Criteria.where("libraryId").is(libraryId)), "library_items");
            result.add(new LibrarySummary(libraryId, library.getString("name"), library.getString("description"),
                    library.getBoolean("isPublic", false), count, previews));
        }
        return result;
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        return mongoTemplate.exists(new Query(Criteria.where("followerId").is(followerId).and("followingId").is(followingId)), "user_follows");
    }

    @Override
    public void follow(Long followerId, Long followingId) {
        Query pair = new Query(Criteria.where("followerId").is(followerId).and("followingId").is(followingId));
        Update insert = new Update().setOnInsert("_id", ids.nextId("user_follows")).setOnInsert("createdAt", Instant.now());
        try {
            mongoTemplate.upsert(pair, insert, "user_follows");
        } catch (DuplicateKeyException ex) {
            // A concurrent request created the same follow; the desired state already holds.
        }
    }

    @Override
    public void unfollow(Long followerId, Long followingId) {
        mongoTemplate.remove(new Query(Criteria.where("followerId").is(followerId).and("followingId").is(followingId)), "user_follows");
    }

    @Override
    public void updateProfile(Long userId, String bio, String avatarUrl) {
        mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(userId)),
                new Update().set("bio", bio).set("avatarUrl", avatarUrl).set("updatedAt", Instant.now()), "users");
    }

    @Override
    public void replaceFavoriteGenres(Long userId, List<Long> genreIds) {
        mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(userId)),
                new Update().set("favoriteGenreIds",
                        genreIds == null ? List.of() : genreIds.stream().distinct().toList()),
                "users");
    }

    @Override
    public boolean genresExist(List<Long> genreIds) {
        List<Long> wanted = genreIds.stream().distinct().toList();
        return wanted.isEmpty()
                || mongoTemplate.count(new Query(Criteria.where("_id").in(wanted)), "genres") == wanted.size();
    }

    private ProfileUserRef profileUser(Long id) {
        Document user = mongoTemplate.findById(id, Document.class, "users");
        return user == null || !user.getBoolean("active", true) ? null
                : new ProfileUserRef(id, user.getString("username"), user.getString("displayName"), user.getString("avatarUrl"));
    }

    private String firstPerson(Document work, String field, String collection) {
        List<Long> ids = documentIds(work, field);
        if (ids.isEmpty()) return null;
        Document person = mongoTemplate.findById(ids.getFirst(), Document.class, collection);
        return person == null ? null : person.getString("fullName");
    }

    private List<Long> documentIds(Document document, String field) {
        if (document == null) return List.of();
        Object value = document.get(field);
        if (!(value instanceof List<?> list)) return List.of();
        List<Long> result = new ArrayList<>();
        for (Object item : list) if (item instanceof Number number) result.add(number.longValue());
        return result;
    }

    private Instant toInstant(Object value) {
        if (value instanceof Instant instant) return instant;
        if (value instanceof java.util.Date date) return date.toInstant();
        return null;
    }
}
