package com.storysphere.presentation.dto;

public record RecommendationItemResponse(
        Long id,
        String kind,
        String title,
        String imageUrl,
        Integer year,
        String reason,
        String strategy,
        double score
) {
}
