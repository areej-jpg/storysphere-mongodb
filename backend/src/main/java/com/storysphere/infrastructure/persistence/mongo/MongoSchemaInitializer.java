package com.storysphere.infrastructure.persistence.mongo;

import com.mongodb.client.model.Collation;
import com.mongodb.client.model.CollationStrength;
import com.mongodb.client.model.IndexOptions;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Prepares the database before the web server accepts requests: verifies transaction support,
 * cleans up data that would violate the unique indexes, creates the indexes and aligns the
 * id sequences. Safe to run on every start.
 *
 * <p>Nothing is discarded: every removed document is first copied to {@value #ARCHIVE}.
 * Duplicate user accounts are never merged automatically; startup stops and lists them.
 */
@Component
public class MongoSchemaInitializer implements SmartInitializingSingleton {

    public static final String ARCHIVE = "migration_archive";

    private static final Logger log = LoggerFactory.getLogger(MongoSchemaInitializer.class);
    private static final Collation CASE_INSENSITIVE = Collation.builder()
            .locale("en").collationStrength(CollationStrength.SECONDARY).build();
    private static final List<String> SEQUENCED = List.of("users", "ratings", "reviews", "review_likes",
            "review_comments", "libraries", "library_items", "user_follows", "watch_parties");

    private final MongoTemplate mongoTemplate;

    public MongoSchemaInitializer(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void afterSingletonsInstantiated() {
        initialize();
    }

    public void initialize() {
        requireTransactionSupport();
        // Checked first so that nothing is modified when manual action is needed.
        rejectDuplicateAccounts("username");
        rejectDuplicateAccounts("email");

        reassignConflictingSeedReview();
        for (String target : List.of("bookId", "movieId")) {
            removeDuplicateRatings(target);
            removeDuplicateReviews(target);
        }
        removeDuplicates("review_likes", "reviewId", "userId");
        removeDuplicates("user_follows", "followerId", "followingId");
        removeDuplicates("library_items", "libraryId", "bookId");
        removeDuplicates("library_items", "libraryId", "movieId");
        removeOrphans("review_likes", "reviewId", "reviews");
        removeOrphans("review_comments", "reviewId", "reviews");
        removeOrphans("library_items", "libraryId", "libraries");

        createIndexes();
        synchronizeSequences();
    }

    private void requireTransactionSupport() {
        Document hello = mongoTemplate.executeCommand(new Document("hello", 1));
        if (!hello.containsKey("setName") && !"isdbgrid".equals(hello.getString("msg"))) {
            throw new IllegalStateException("StorySphere needs MongoDB transactions, but this server is a "
                    + "standalone. Start it as a replica set (see docs/setup.md, 'MongoDB').");
        }
    }

    private void rejectDuplicateAccounts(String field) {
        List<Document> pipeline = List.of(
                new Document("$match", new Document(field, new Document("$type", "string"))),
                new Document("$group", new Document("_id", "$" + field)
                        .append("ids", new Document("$push", "$_id"))),
                new Document("$match", new Document("ids.1", new Document("$exists", true))));
        List<Document> groups = mongoTemplate.getCollection("users").aggregate(pipeline)
                .collation(CASE_INSENSITIVE).allowDiskUse(true).into(new ArrayList<>());
        if (!groups.isEmpty()) {
            List<Object> ids = groups.stream().map(group -> group.get("ids")).map(Object.class::cast).toList();
            throw new IllegalStateException("Cannot create the unique index on users." + field
                    + ": accounts share the same value (user ids " + ids + "). Rename or remove all but one of "
                    + "each group, then restart. See docs/setup.md, 'Existing data'.");
        }
    }

    /**
     * Earlier releases seeded two reviews of movie 2 for demo_maya. The second one is moved to
     * demo_noura, matching the current seed data, so neither text is lost.
     */
    private void reassignConflictingSeedReview() {
        Document seeded = mongoTemplate.findOne(
                new Query(Criteria.where("seedKey").is("demo-review-19").and("isDemo").is(true)),
                Document.class, "reviews");
        Document noura = mongoTemplate.findOne(
                new Query(Criteria.where("username").is("demo_noura")), Document.class, "users");
        if (seeded == null || noura == null || seeded.get("movieId") == null) return;

        boolean conflicting = mongoTemplate.exists(new Query(Criteria.where("userId").is(seeded.get("userId"))
                .and("movieId").is(seeded.get("movieId")).and("_id").ne(seeded.get("_id"))), "reviews");
        boolean nouraFree = !mongoTemplate.exists(new Query(Criteria.where("userId").is(noura.get("_id"))
                .and("movieId").is(seeded.get("movieId"))), "reviews");
        if (conflicting && nouraFree) {
            mongoTemplate.updateFirst(new Query(Criteria.where("_id").is(seeded.get("_id"))),
                    new Update().set("userId", noura.get("_id")).set("ratingId", null), "reviews");
        }
    }

    /** Keeps the most recently updated rating and repoints reviews that linked to the others. */
    private void removeDuplicateRatings(String target) {
        for (List<Object> ids : duplicateGroups("ratings", "userId", target, new Document("updatedAt", -1).append("_id", -1))) {
            Object keep = ids.getFirst();
            for (Object extra : ids.subList(1, ids.size())) {
                mongoTemplate.updateMulti(new Query(Criteria.where("ratingId").is(extra)),
                        new Update().set("ratingId", keep), "reviews");
                archiveAndRemove("ratings", extra, "duplicate of " + keep);
            }
        }
    }

    /** Keeps the most recently updated review; likes and comments of the others move to it. */
    private void removeDuplicateReviews(String target) {
        for (List<Object> ids : duplicateGroups("reviews", "userId", target, new Document("updatedAt", -1).append("_id", -1))) {
            Object keep = ids.getFirst();
            for (Object extra : ids.subList(1, ids.size())) {
                Query children = new Query(Criteria.where("reviewId").is(extra));
                mongoTemplate.updateMulti(children, new Update().set("reviewId", keep), "review_comments");
                mongoTemplate.updateMulti(children, new Update().set("reviewId", keep), "review_likes");
                archiveAndRemove("reviews", extra, "duplicate of " + keep);
            }
        }
    }

    private void removeDuplicates(String collection, String owner, String target) {
        for (List<Object> ids : duplicateGroups(collection, owner, target, new Document("_id", 1))) {
            for (Object extra : ids.subList(1, ids.size())) {
                archiveAndRemove(collection, extra, "duplicate of " + ids.getFirst());
            }
        }
    }

    private List<List<Object>> duplicateGroups(String collection, String owner, String target, Document keepOrder) {
        List<Document> pipeline = List.of(
                new Document("$match", new Document(target, new Document("$type", "number"))),
                new Document("$sort", keepOrder),
                new Document("$group", new Document("_id",
                        new Document("owner", "$" + owner).append("target", "$" + target))
                        .append("ids", new Document("$push", "$_id"))),
                new Document("$match", new Document("ids.1", new Document("$exists", true))));
        List<List<Object>> result = new ArrayList<>();
        for (Document group : mongoTemplate.getCollection(collection).aggregate(pipeline).allowDiskUse(true)) {
            result.add(new ArrayList<>(group.getList("ids", Object.class)));
        }
        return result;
    }

    private void removeOrphans(String collection, String reference, String parent) {
        List<Document> pipeline = List.of(
                new Document("$lookup", new Document("from", parent).append("localField", reference)
                        .append("foreignField", "_id").append("as", "parent")),
                new Document("$match", new Document("parent", new Document("$size", 0))),
                new Document("$project", new Document("_id", 1)));
        for (Document orphan : mongoTemplate.getCollection(collection).aggregate(pipeline).allowDiskUse(true)) {
            archiveAndRemove(collection, orphan.get("_id"), "parent in " + parent + " no longer exists");
        }
    }

    private void archiveAndRemove(String collection, Object id, String reason) {
        Query byId = new Query(Criteria.where("_id").is(id));
        Document document = mongoTemplate.findOne(byId, Document.class, collection);
        if (document == null) return;
        mongoTemplate.upsert(new Query(Criteria.where("_id").is(collection + ":" + id)),
                new Update().set("collection", collection).set("reason", reason)
                        .set("archivedAt", Instant.now()).set("document", document),
                ARCHIVE);
        mongoTemplate.remove(byId, collection);
        log.warn("Archived and removed {} _id={}: {}", collection, id, reason);
    }

    private void createIndexes() {
        uniquePerTarget("ratings", "uq_ratings_user_book", "userId", "bookId");
        uniquePerTarget("ratings", "uq_ratings_user_movie", "userId", "movieId");
        uniquePerTarget("reviews", "uq_reviews_user_book", "userId", "bookId");
        uniquePerTarget("reviews", "uq_reviews_user_movie", "userId", "movieId");
        uniquePerTarget("library_items", "uq_library_items_book", "libraryId", "bookId");
        uniquePerTarget("library_items", "uq_library_items_movie", "libraryId", "movieId");
        unique("review_likes", "uq_review_likes_review_user", "reviewId", "userId");
        unique("user_follows", "uq_user_follows_pair", "followerId", "followingId");
        uniqueAccountField("uq_users_username", "username");
        uniqueAccountField("uq_users_email", "email");
    }

    private void unique(String collection, String name, String first, String second) {
        mongoTemplate.getCollection(collection).createIndex(
                new Document(first, 1).append(second, 1), new IndexOptions().name(name).unique(true));
    }

    /** Partial: documents store the unused target (bookId or movieId) as an explicit null. */
    private void uniquePerTarget(String collection, String name, String owner, String target) {
        mongoTemplate.getCollection(collection).createIndex(
                new Document(owner, 1).append(target, 1),
                new IndexOptions().name(name).unique(true)
                        .partialFilterExpression(new Document(target, new Document("$type", "number"))));
    }

    private void uniqueAccountField(String name, String field) {
        mongoTemplate.getCollection("users").createIndex(
                new Document(field, 1),
                new IndexOptions().name(name).unique(true).collation(CASE_INSENSITIVE)
                        .partialFilterExpression(new Document(field, new Document("$type", "string"))));
    }

    private void synchronizeSequences() {
        for (String collection : SEQUENCED) {
            Document last = mongoTemplate.getCollection(collection).find()
                    .sort(new Document("_id", -1)).limit(1).first();
            if (last != null && last.get("_id") instanceof Number id) {
                mongoTemplate.upsert(new Query(Criteria.where("_id").is(collection)),
                        new Update().max("sequence", id.longValue()), "sequences");
            }
        }
    }
}
