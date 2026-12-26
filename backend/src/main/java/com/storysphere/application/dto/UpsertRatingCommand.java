package com.storysphere.application.dto;

public record UpsertRatingCommand(
        Long userId,
        Long bookId,
        Long movieId,
        int score
) {
}
