package com.storysphere.presentation.dto;

import java.time.Instant;
import java.util.List;

public record ReviewDetailResponse(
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
        List<ReviewCommentResponse> comments,
        Instant createdAt,
        Instant updatedAt
) {
}
