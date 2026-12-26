package com.storysphere.domain.model;

/** Outcome of an atomic create-or-update of a rating. */
public record RatingUpsert(UserRating rating, boolean created) {
}
