package com.storysphere.domain.model;

import java.util.List;

public record MovieDetail(
        Long id,
        String title,
        String originalTitle,
        String synopsis,
        String posterImageUrl,
        Integer releaseYear,
        Integer runtimeMinutes,
        List<PersonCredit> directors,
        List<GenreLabel> genres,
        RatingSummary rating,
        List<ReviewItem> reviews,
        List<AdaptationRef> adaptations,
        List<RelatedWork> recommendations
) {
}
