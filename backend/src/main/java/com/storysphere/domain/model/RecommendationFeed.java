package com.storysphere.domain.model;

import java.util.List;

/**
 * Personalized recommendation sections for a signed-in user.
 */
public record RecommendationFeed(
        List<RecommendationItem> forYou,
        List<RecommendationItem> byGenre,
        List<RecommendationItem> byAuthors,
        List<RecommendationItem> byDirectors,
        List<RecommendationItem> fromSimilarUsers
) {
    public static RecommendationFeed empty() {
        return new RecommendationFeed(List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
