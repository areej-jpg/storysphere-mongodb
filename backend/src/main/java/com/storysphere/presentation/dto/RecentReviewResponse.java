package com.storysphere.presentation.dto;

import java.time.Instant;

public record RecentReviewResponse(
        Long reviewId,
        Long workId,
        String kind,
        String workTitle,
        String coverUrl,
        String title,
        String body,
        Instant createdAt
) {
}
