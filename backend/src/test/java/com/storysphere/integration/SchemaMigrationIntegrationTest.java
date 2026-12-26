package com.storysphere.integration;

import com.storysphere.infrastructure.persistence.mongo.MongoSchemaInitializer;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Starts from a database without unique indexes, as left behind by earlier releases. */
class SchemaMigrationIntegrationTest extends MongoIntegrationTest {

    @Autowired private MongoSchemaInitializer initializer;

    private void dropIndexes() {
        List.of("users", "ratings", "review_likes").forEach(name -> mongo.getCollection(name).dropIndexes());
    }

    @AfterEach
    void restoreIndexes() {
        List.of("users", "ratings", "review_likes").forEach(name -> mongo.getCollection(name).deleteMany(new Document()));
        initializer.initialize();
    }

    private void rating(long id, int score, Instant updated) {
        mongo.insert(new Document("_id", id).append("userId", 1L).append("bookId", 1L)
                .append("movieId", null).append("score", score).append("updatedAt", updated), "ratings");
    }

    @Test
    void archivesDuplicatesAndOrphansThenCreatesIndexes() {
        dropIndexes();
        rating(1, 2, Instant.parse("2026-01-01T00:00:00Z"));
        rating(2, 5, Instant.parse("2026-02-01T00:00:00Z"));
        mongo.insert(new Document("_id", 7L).append("reviewId", 424242L).append("userId", 1L), "review_likes");

        initializer.initialize();
        initializer.initialize();

        assertEquals(1, count("ratings"));
        assertEquals(1, count("ratings", "_id", 2L));
        assertEquals(0, count("review_likes"));
        assertEquals(2, count(MongoSchemaInitializer.ARCHIVE));
    }

    @Test
    void refusesToMergeDuplicateAccounts() {
        dropIndexes();
        mongo.insert(new Document("_id", 900L).append("username", "twin").append("email", "x@example.com"), "users");
        mongo.insert(new Document("_id", 901L).append("username", "TWIN").append("email", "y@example.com"), "users");

        assertThrows(IllegalStateException.class, initializer::initialize);
        assertEquals(1, count("users", "_id", 901L));
    }
}
