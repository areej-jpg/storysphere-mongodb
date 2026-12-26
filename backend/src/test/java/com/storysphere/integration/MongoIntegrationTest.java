package com.storysphere.integration;

import com.storysphere.infrastructure.persistence.mongo.MongoDataSeeder;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Base class for tests against a real MongoDB replica set.
 * Start one with {@code docker compose up -d mongodb}.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class MongoIntegrationTest {

    protected static final int THREADS = 12;

    @Autowired
    protected MongoTemplate mongo;

    @Autowired
    protected MongoDataSeeder seeder;

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        String uri = System.getenv().getOrDefault("STORYSPHERE_TEST_MONGODB_URI",
                "mongodb://localhost:27017/storysphere_it");
        registry.add("spring.data.mongodb.uri", () -> uri);
    }

    @BeforeEach
    void resetDatabase() {
        String name = mongo.getDb().getName();
        assertTrue(name.endsWith("_it") || name.endsWith("_test"),
                "Refusing to wipe database '" + name + "': its name must end in _it or _test");
        // Delete documents only, so the unique indexes stay in place.
        for (String collection : mongo.getCollectionNames()) {
            mongo.getCollection(collection).deleteMany(new Document());
        }
        seeder.run(null);
    }

    protected long count(String collection) {
        return mongo.count(new Query(), collection);
    }

    protected long count(String collection, String field, Object value) {
        return mongo.count(new Query(Criteria.where(field).is(value)), collection);
    }

    /** Releases all tasks at once and returns each result, or the exception it threw. */
    protected static List<Object> race(List<Callable<Object>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Object>> futures = new ArrayList<>();
            for (Callable<Object> task : tasks) {
                futures.add(pool.submit(() -> {
                    start.await();
                    try {
                        return task.call();
                    } catch (Exception ex) {
                        return ex;
                    }
                }));
            }
            start.countDown();
            List<Object> results = new ArrayList<>();
            for (Future<Object> future : futures) {
                results.add(future.get(60, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    protected static List<Object> race(Callable<Object> task) throws Exception {
        return race(java.util.Collections.nCopies(THREADS, task));
    }
}
