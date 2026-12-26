package com.storysphere.domain.model;

import java.time.Instant;

public record ReviewItem(
        Long id,
        String reviewerName,
        String title,
        String body,
        Integer linkedScore,
        Instant createdAt
) {
}
