package com.storysphere.presentation.controller;

import com.storysphere.application.dto.RatingResult;
import com.storysphere.application.dto.UpsertRatingCommand;
import com.storysphere.application.port.in.RateWorkUseCase;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.User;
import com.storysphere.domain.model.UserRating;
import com.storysphere.presentation.dto.MyRatingResponse;
import com.storysphere.presentation.dto.RatingSummaryResponse;
import com.storysphere.presentation.dto.UpsertRatingRequest;
import com.storysphere.presentation.dto.UserRatingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RateWorkUseCase rateWorkUseCase;

    public RatingController(RateWorkUseCase rateWorkUseCase) {
        this.rateWorkUseCase = rateWorkUseCase;
    }

    @PutMapping
    public ResponseEntity<UserRatingResponse> upsert(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpsertRatingRequest request
    ) {
        requireUser(user);
        RatingResult result = rateWorkUseCase.upsert(new UpsertRatingCommand(
                user.getId(),
                request.bookId(),
                request.movieId(),
                request.score()
        ));
        UserRating rating = result.rating();
        UserRatingResponse body = new UserRatingResponse(
                rating.id(),
                rating.bookId(),
                rating.movieId(),
                rating.score(),
                result.created(),
                new RatingSummaryResponse(result.summary().average(), result.summary().count())
        );
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(body);
    }

    @GetMapping("/me")
    public ResponseEntity<MyRatingResponse> myRating(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Long movieId
    ) {
        requireUser(user);
        boolean hasBook = bookId != null;
        boolean hasMovie = movieId != null;
        if (hasBook == hasMovie) {
            throw new BusinessRuleViolationException("Provide exactly one of bookId or movieId");
        }

        UserRating rating = (hasBook
                ? rateWorkUseCase.findMineForBook(user.getId(), bookId)
                : rateWorkUseCase.findMineForMovie(user.getId(), movieId))
                .orElseThrow(() -> new ResourceNotFoundException("No rating found for this work"));

        return ResponseEntity.ok(new MyRatingResponse(
                rating.id(),
                rating.bookId(),
                rating.movieId(),
                rating.score()
        ));
    }

    private static void requireUser(User user) {
        if (user == null || user.getId() == null) {
            throw InvalidCredentialsException.invalidLogin();
        }
    }
}
