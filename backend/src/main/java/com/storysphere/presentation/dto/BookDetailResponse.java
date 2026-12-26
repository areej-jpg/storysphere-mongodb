package com.storysphere.presentation.dto;

import java.util.List;

public record BookDetailResponse(
        Long id,
        String title,
        String subtitle,
        String synopsis,
        String coverImageUrl,
        Integer publicationYear,
        String publisher,
        List<PersonCreditResponse> authors,
        List<GenreResponse> genres,
        RatingSummaryResponse rating,
        List<ReviewResponse> reviews,
        List<AdaptationResponse> adaptations,
        List<RelatedWorkResponse> recommendations
) {
}
