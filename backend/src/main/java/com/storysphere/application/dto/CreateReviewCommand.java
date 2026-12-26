package com.storysphere.application.dto;

public record CreateReviewCommand(
        Long userId,
        Long bookId,
        Long movieId,
        String title,
        String body,
        boolean containsSpoilers
) {
}
