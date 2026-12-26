package com.storysphere.domain.repository;

import com.storysphere.domain.model.RatingSummary;
import com.storysphere.domain.model.RatingUpsert;
import com.storysphere.domain.model.UserRating;

import java.util.Optional;

public interface RatingRepository {

    Optional<UserRating> findByUserAndBook(Long userId, Long bookId);

    Optional<UserRating> findByUserAndMovie(Long userId, Long movieId);

    RatingUpsert upsert(Long userId, Long bookId, Long movieId, int score);

    RatingSummary summarizeBook(Long bookId);

    RatingSummary summarizeMovie(Long movieId);

    boolean bookExists(Long bookId);

    boolean movieExists(Long movieId);
}
