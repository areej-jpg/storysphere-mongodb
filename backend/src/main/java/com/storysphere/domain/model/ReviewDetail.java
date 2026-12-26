package com.storysphere.domain.model;

import java.time.Instant;
import java.util.List;

public record ReviewDetail(
        Long id,
        Long userId,
        String reviewerName,
        Long bookId,
        Long movieId,
        String title,
        String body,
        boolean containsSpoilers,
        Integer linkedScore,
        long likeCount,
        boolean likedByMe,
        List<ReviewComment> comments,
        Instant createdAt,
        Instant updatedAt
) {
}
