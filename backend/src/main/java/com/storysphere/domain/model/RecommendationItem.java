package com.storysphere.domain.model;

/**
 * A recommended catalog work with an explanation of why it was suggested.
 */
public record RecommendationItem(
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
