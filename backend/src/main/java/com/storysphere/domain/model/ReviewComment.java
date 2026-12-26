package com.storysphere.domain.model;

import java.time.Instant;

public record ReviewComment(
        Long id,
        Long reviewId,
        Long userId,
        String authorName,
        String body,
        Instant createdAt,
        Instant updatedAt
) {
}
