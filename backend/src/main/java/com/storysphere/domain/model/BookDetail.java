package com.storysphere.domain.model;

import java.util.List;

public record BookDetail(
        Long id,
        String title,
        String subtitle,
        String synopsis,
        String coverImageUrl,
        Integer publicationYear,
        String publisher,
        List<PersonCredit> authors,
        List<GenreLabel> genres,
        RatingSummary rating,
        List<ReviewItem> reviews,
        List<AdaptationRef> adaptations,
        List<RelatedWork> recommendations
) {
}
