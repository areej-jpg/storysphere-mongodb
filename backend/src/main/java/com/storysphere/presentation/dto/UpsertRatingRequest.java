package com.storysphere.presentation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpsertRatingRequest(
        Long bookId,
        Long movieId,
        @NotNull @Min(1) @Max(5) Integer score
) {
}
