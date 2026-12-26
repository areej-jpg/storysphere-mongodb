package com.storysphere.presentation.dto;

import java.util.List;

public record RecommendationFeedResponse(
        List<RecommendationItemResponse> forYou,
        List<RecommendationItemResponse> byGenre,
        List<RecommendationItemResponse> byAuthors,
        List<RecommendationItemResponse> byDirectors,
        List<RecommendationItemResponse> fromSimilarUsers
) {
}
