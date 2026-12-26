package com.storysphere.presentation.dto;

import java.time.Instant;

public record ReviewCommentResponse(
        Long id,
        Long reviewId,
        Long userId,
        String authorName,
        String body,
        Instant createdAt,
        Instant updatedAt
) {
}
