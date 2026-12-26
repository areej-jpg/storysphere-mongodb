package com.storysphere.integration;

import com.storysphere.application.dto.CreateReviewCommand;
import com.storysphere.application.dto.RatingResult;
import com.storysphere.application.dto.RegisterUserCommand;
import com.storysphere.application.dto.UpsertRatingCommand;
import com.storysphere.application.port.in.ManageLibrariesUseCase;
import com.storysphere.application.port.in.ManageProfileUseCase;
import com.storysphere.application.port.in.ManageReviewsUseCase;
import com.storysphere.application.port.in.RateWorkUseCase;
import com.storysphere.application.port.in.RegisterUserUseCase;
import com.storysphere.domain.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Simultaneous identical requests must leave exactly one record. */
class ConcurrencyIntegrationTest extends MongoIntegrationTest {

    @Autowired private RateWorkUseCase ratings;
    @Autowired private ManageReviewsUseCase reviews;
    @Autowired private ManageProfileUseCase profiles;
    @Autowired private ManageLibrariesUseCase libraries;
    @Autowired private RegisterUserUseCase registration;

    private static long failures(List<Object> results) {
        return results.stream().filter(Exception.class::isInstance).count();
    }

    @Test
    void duplicateRatingsCannotBeCreated() throws Exception {
        List<Object> results = race(() -> ratings.upsert(new UpsertRatingCommand(1L, 1L, null, 4)));

        assertEquals(0, failures(results), results.toString());
        assertEquals(1, count("ratings"));
        assertEquals(1, results.stream().map(RatingResult.class::cast).filter(RatingResult::created).count());
    }

    @Test
    void duplicateReviewsCannotBeCreated() throws Exception {
        long before = count("reviews");

        List<Object> results = race(() -> reviews.create(
                new CreateReviewCommand(1L, 1L, null, "Title", "Body", false)));

        assertEquals(THREADS - 1, results.stream().filter(DuplicateResourceException.class::isInstance).count());
        assertEquals(before + 1, count("reviews"));
    }

    @Test
    void duplicateLikesCannotBeCreated() throws Exception {
        long reviewId = reviews.create(new CreateReviewCommand(1L, 1L, null, null, "Body", false)).id();

        List<Object> results = race(() -> reviews.like(reviewId, 2L));

        assertEquals(0, failures(results), results.toString());
        assertEquals(1, count("review_likes", "reviewId", reviewId));
    }

    @Test
    void duplicateFollowsCannotBeCreated() throws Exception {
        List<Object> results = race(() -> profiles.follow(1L, 2L));

        assertEquals(0, failures(results), results.toString());
        assertEquals(1, count("user_follows"));
    }

    @Test
    void duplicateLibraryEntriesCannotBeCreated() throws Exception {
        long libraryId = libraries.create(1L, "Shelf", null, false).id();

        List<Object> results = race(() -> libraries.addWork(1L, libraryId, 1L, null));

        assertEquals(0, failures(results), results.toString());
        assertEquals(1, count("library_items"));
    }

    @Test
    void duplicateRegistrationsAreRejected() throws Exception {
        List<Object> results = race(() -> registration.register(
                new RegisterUserCommand("newreader", "new@example.com", "password123", null)));

        assertEquals(THREADS - 1, results.stream().filter(DuplicateResourceException.class::isInstance).count(),
                results.toString());
        assertEquals(1, count("users", "username", "newreader"));
    }

    @Test
    void usernamesAndEmailsAreUniqueIgnoringCase() throws Exception {
        List<Callable<Object>> tasks = new ArrayList<>();
        tasks.add(() -> registration.register(
                new RegisterUserCommand("CaseUser", "a@example.com", "password123", null)));
        tasks.add(() -> registration.register(
                new RegisterUserCommand("caseuser", "b@example.com", "password123", null)));

        List<Object> results = race(tasks);

        assertEquals(1, results.stream().filter(DuplicateResourceException.class::isInstance).count(),
                results.toString());
    }
}
