package com.storysphere.application.port.in;

import com.storysphere.application.dto.RatingResult;
import com.storysphere.application.dto.UpsertRatingCommand;
import com.storysphere.domain.model.UserRating;

import java.util.Optional;

public interface RateWorkUseCase {

    RatingResult upsert(UpsertRatingCommand command);

    Optional<UserRating> findMineForBook(Long userId, Long bookId);

    Optional<UserRating> findMineForMovie(Long userId, Long movieId);
}
