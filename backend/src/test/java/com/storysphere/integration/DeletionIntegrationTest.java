package com.storysphere.integration;

import com.storysphere.application.dto.CreateReviewCommand;
import com.storysphere.application.port.in.ManageLibrariesUseCase;
import com.storysphere.application.port.in.ManageReviewsUseCase;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.repository.ReviewRepository;
import com.storysphere.infrastructure.persistence.mongo.MongoTransactionRunner;
import org.bson.Document;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeletionIntegrationTest extends MongoIntegrationTest {

    @Autowired private ManageReviewsUseCase reviews;
    @Autowired private ReviewRepository reviewRepository;
    @Autowired private ManageLibrariesUseCase libraries;
    @Autowired private MongoTransactionRunner transactions;

    private long newReview() {
        return reviews.create(new CreateReviewCommand(1L, 1L, null, null, "Body", false)).id();
    }

    @Test
    void deletingAReviewDeletesItsLikesAndComments() {
        long reviewId = newReview();
        reviews.like(reviewId, 2L);
        reviews.addComment(reviewId, 2L, "Nice");

        reviews.delete(reviewId, 1L);

        assertEquals(0, count("reviews", "_id", reviewId));
        assertEquals(0, count("review_likes", "reviewId", reviewId));
        assertEquals(0, count("review_comments", "reviewId", reviewId));
    }

    @RepeatedTest(5)
    void likesAndCommentsRacingADeleteLeaveNoOrphans() throws Exception {
        long reviewId = newReview();
        List<Callable<Object>> tasks = new ArrayList<>();
        for (long user = 2; user <= 6; user++) {
            long userId = user;
            tasks.add(() -> reviews.like(reviewId, userId));
            tasks.add(() -> reviews.addComment(reviewId, userId, "Racing"));
        }
        tasks.add(() -> {
            reviews.delete(reviewId, 1L);
            return "deleted";
        });

        List<Object> results = race(tasks);

        assertTrue(results.contains("deleted"), results.toString());
        // Requests that lose to the delete may only fail as "not found".
        assertTrue(results.stream().filter(Exception.class::isInstance)
                .allMatch(ResourceNotFoundException.class::isInstance), results.toString());
        assertEquals(0, count("review_likes", "reviewId", reviewId));
        assertEquals(0, count("review_comments", "reviewId", reviewId));
    }

    @Test
    void updatingADeletedReviewDoesNotRecreateIt() {
        long reviewId = newReview();
        reviews.delete(reviewId, 1L);

        assertThrows(ResourceNotFoundException.class,
                () -> reviewRepository.update(reviewId, "t", "b", false, null));
        assertEquals(0, count("reviews", "_id", reviewId));
    }

    @Test
    void failedTransactionRollsBackEveryWrite() {
        long reviewId = newReview();
        reviews.like(reviewId, 2L);
        Query likes = new Query(Criteria.where("reviewId").is(reviewId));

        assertThrows(IllegalStateException.class, () -> transactions.run(() -> {
            mongo.remove(likes, "review_likes");
            mongo.insert(new Document("_id", 9999L), "review_comments");
            throw new IllegalStateException("boom");
        }));

        assertEquals(1, count("review_likes", "reviewId", reviewId));
        assertEquals(0, count("review_comments", "_id", 9999L));
    }

    @Test
    void deletingALibraryDeletesItsItems() {
        long libraryId = libraries.create(1L, "Shelf", null, false).id();
        libraries.addWork(1L, libraryId, 1L, null);

        libraries.delete(1L, libraryId);

        assertEquals(0, count("library_items", "libraryId", libraryId));
    }
}
