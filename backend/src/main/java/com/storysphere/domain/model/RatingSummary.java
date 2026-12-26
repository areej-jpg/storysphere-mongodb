package com.storysphere.domain.model;

public record RatingSummary(Double average, long count) {
    public static RatingSummary empty() {
        return new RatingSummary(null, 0);
    }
}
