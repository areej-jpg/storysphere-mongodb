package com.storysphere.presentation.dto;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        String reviewerName,
        String title,
        String body,
        Integer linkedScore,
        Instant createdAt
) {
}
