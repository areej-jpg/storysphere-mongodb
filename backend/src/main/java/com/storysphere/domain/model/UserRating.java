package com.storysphere.domain.model;

import java.time.Instant;

/**
 * A user's star rating for exactly one book or movie (score 1–5).
 */
public record UserRating(
        Long id,
        Long userId,
        Long bookId,
        Long movieId,
        int score,
        Instant createdAt,
        Instant updatedAt
) {
}
