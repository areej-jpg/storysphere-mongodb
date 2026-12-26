package com.storysphere.application.dto;

public record UpdateReviewCommand(
        Long reviewId,
        Long userId,
        String title,
        String body,
        boolean containsSpoilers
) {
}
