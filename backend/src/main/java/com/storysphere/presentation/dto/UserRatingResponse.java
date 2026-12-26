package com.storysphere.presentation.dto;

public record UserRatingResponse(
        Long id,
        Long bookId,
        Long movieId,
        int score,
        boolean created,
        RatingSummaryResponse summary
) {
}
