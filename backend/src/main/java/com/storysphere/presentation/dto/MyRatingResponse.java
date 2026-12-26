package com.storysphere.presentation.dto;

public record MyRatingResponse(
        Long id,
        Long bookId,
        Long movieId,
        int score
) {
}
