package com.storysphere.integration;

import com.storysphere.domain.model.ProfileStats;
import com.storysphere.domain.repository.ProfileRepository;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProfileStatsIntegrationTest extends MongoIntegrationTest {

    @Autowired
    private ProfileRepository profiles;

    private void rating(long id, Long bookId, Long movieId) {
        mongo.insert(new Document("_id", id).append("userId", 500L)
                .append("bookId", bookId).append("movieId", movieId).append("score", 5), "ratings");
    }

    private ProfileStats stats() {
        return profiles.findStats(500L, true);
    }

    @Test
    void bookRatingCountsOnlyAsBook() {
        rating(1001, 1L, null);

        assertEquals(1, stats().booksRated());
        assertEquals(0, stats().moviesRated());
    }

    @Test
    void movieRatingCountsOnlyAsMovie() {
        rating(1001, null, 1L);

        assertEquals(0, stats().booksRated());
        assertEquals(1, stats().moviesRated());
    }

    @Test
    void nullAndMissingTargetsAreNotCounted() {
        rating(1001, 1L, null);
        rating(1002, null, 1L);
        rating(1003, null, null);
        mongo.insert(new Document("_id", 1004L).append("userId", 500L).append("score", 3), "ratings");

        assertEquals(1, stats().booksRated());
        assertEquals(1, stats().moviesRated());
    }
}
