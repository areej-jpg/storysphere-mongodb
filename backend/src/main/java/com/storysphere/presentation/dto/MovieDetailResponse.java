package com.storysphere.presentation.dto;

import java.util.List;

public record MovieDetailResponse(
        Long id,
        String title,
        String originalTitle,
        String synopsis,
        String posterImageUrl,
        Integer releaseYear,
        Integer runtimeMinutes,
        List<PersonCreditResponse> directors,
        List<GenreResponse> genres,
        RatingSummaryResponse rating,
        List<ReviewResponse> reviews,
        List<AdaptationResponse> adaptations,
        List<RelatedWorkResponse> recommendations
) {
}
