package com.storysphere.domain.model;

import java.time.Instant;

public record RecentReviewRef(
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
