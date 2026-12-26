package com.storysphere.application.service;

import com.storysphere.application.dto.RatingResult;
import com.storysphere.application.dto.UpsertRatingCommand;
import com.storysphere.application.port.in.RateWorkUseCase;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.RatingSummary;
import com.storysphere.domain.model.RatingUpsert;
import com.storysphere.domain.model.UserRating;
import com.storysphere.domain.repository.RatingRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RatingService implements RateWorkUseCase {

    private static final int MIN_SCORE = 1;
    private static final int MAX_SCORE = 5;

    private final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    @Override
    public RatingResult upsert(UpsertRatingCommand command) {
        validateScore(command.score());
        Target target = resolveTarget(command.bookId(), command.movieId());

        RatingUpsert saved = ratingRepository.upsert(
                command.userId(), target.bookId(), target.movieId(), command.score());
        RatingSummary summary = target.bookId() != null
                ? ratingRepository.summarizeBook(target.bookId())
                : ratingRepository.summarizeMovie(target.movieId());

        return new RatingResult(saved.rating(), saved.created(), summary);
    }

    @Override
    public Optional<UserRating> findMineForBook(Long userId, Long bookId) {
        return ratingRepository.findByUserAndBook(userId, bookId);
    }

    @Override
    public Optional<UserRating> findMineForMovie(Long userId, Long movieId) {
        return ratingRepository.findByUserAndMovie(userId, movieId);
    }

    private void validateScore(int score) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new BusinessRuleViolationException(
                    "Score must be between %d and %d stars".formatted(MIN_SCORE, MAX_SCORE)
            );
        }
    }

    private Target resolveTarget(Long bookId, Long movieId) {
        boolean hasBook = bookId != null;
        boolean hasMovie = movieId != null;
        if (hasBook == hasMovie) {
            throw new BusinessRuleViolationException("Provide exactly one of bookId or movieId");
        }
        if (hasBook) {
            if (!ratingRepository.bookExists(bookId)) {
                throw new ResourceNotFoundException("Book not found: " + bookId);
            }
            return new Target(bookId, null);
        }
        if (!ratingRepository.movieExists(movieId)) {
            throw new ResourceNotFoundException("Movie not found: " + movieId);
        }
        return new Target(null, movieId);
    }

    private record Target(Long bookId, Long movieId) {
    }
}
