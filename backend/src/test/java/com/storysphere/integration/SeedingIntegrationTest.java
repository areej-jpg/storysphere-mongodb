package com.storysphere.integration;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeedingIntegrationTest extends MongoIntegrationTest {

    private static final List<String> SEEDED = List.of("genres", "authors", "directors", "books", "movies",
            "users", "reviews");

    private Map<String, Long> counts() {
        return SEEDED.stream().collect(java.util.stream.Collectors.toMap(name -> name, this::count));
    }

    @Test
    void restoresMissingCatalogWhenDemoUsersExist() {
        mongo.getCollection("genres").deleteMany(new Document());
        mongo.getCollection("movies").deleteMany(new Document());
        mongo.remove(new Query(Criteria.where("_id").is(3L)), "books");

        seeder.run(null);

        assertEquals(10, count("genres"));
        assertEquals(6, count("movies"));
        assertEquals(10, count("books"));
    }

    @Test
    void repeatedRunsDoNotDuplicate() {
        Map<String, Long> first = counts();

        seeder.run(null);
        seeder.run(null);

        assertEquals(first, counts());
        assertEquals(8, count("users"));
        assertEquals(20, count("reviews"));
    }

    @Test
    void existingDataIsNotOverwritten() {
        mongo.updateFirst(new Query(Criteria.where("username").is("reader1")),
                new Update().set("displayName", "Changed").set("passwordHash", "changed"), "users");
        mongo.updateFirst(new Query(Criteria.where("_id").is(1L)), new Update().set("title", "Edited"), "books");
        mongo.insert(new Document("_id", 100L).append("username", "real").append("email", "real@example.com"), "users");

        seeder.run(null);

        Document reader = mongo.findOne(new Query(Criteria.where("username").is("reader1")), Document.class, "users");
        assertEquals("Changed", reader.getString("displayName"));
        assertEquals("changed", reader.getString("passwordHash"));
        assertEquals("Edited", mongo.findById(1L, Document.class, "books").getString("title"));
        assertEquals(1, count("users", "username", "real"));
    }
}
