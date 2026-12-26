package com.storysphere.application.dto;

import com.storysphere.domain.model.RatingSummary;
import com.storysphere.domain.model.UserRating;

public record RatingResult(
        UserRating rating,
        boolean created,
        RatingSummary summary
) {
}
