package com.storysphere.presentation.controller;

import com.storysphere.application.dto.CreateReviewCommand;
import com.storysphere.application.dto.UpdateReviewCommand;
import com.storysphere.application.port.in.ManageReviewsUseCase;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.InvalidCredentialsException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.ReviewComment;
import com.storysphere.domain.model.ReviewDetail;
import com.storysphere.domain.model.User;
import com.storysphere.presentation.dto.CreateCommentRequest;
import com.storysphere.presentation.dto.CreateReviewRequest;
import com.storysphere.presentation.dto.ReviewCommentResponse;
import com.storysphere.presentation.dto.ReviewDetailResponse;
import com.storysphere.presentation.dto.UpdateCommentRequest;
import com.storysphere.presentation.dto.UpdateReviewRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ManageReviewsUseCase manageReviewsUseCase;

    public ReviewController(ManageReviewsUseCase manageReviewsUseCase) {
        this.manageReviewsUseCase = manageReviewsUseCase;
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewDetailResponse>> list(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Long movieId
    ) {
        Long viewerId = user == null ? null : user.getId();
        boolean hasBook = bookId != null;
        boolean hasMovie = movieId != null;
        if (hasBook == hasMovie) {
            throw new BusinessRuleViolationException("Provide exactly one of bookId or movieId");
        }
        List<ReviewDetail> reviews = hasBook
                ? manageReviewsUseCase.listForBook(bookId, viewerId)
                : manageReviewsUseCase.listForMovie(movieId, viewerId);
        return ResponseEntity.ok(reviews.stream().map(ReviewController::toReview).toList());
    }

    @GetMapping("/reviews/{id}")
    public ResponseEntity<ReviewDetailResponse> get(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        Long viewerId = user == null ? null : user.getId();
        return ResponseEntity.ok(toReview(manageReviewsUseCase.get(id, viewerId)));
    }

    @GetMapping("/reviews/me")
    public ResponseEntity<ReviewDetailResponse> mine(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Long movieId
    ) {
        User current = requireUser(user);
        boolean hasBook = bookId != null;
        boolean hasMovie = movieId != null;
        if (hasBook == hasMovie) {
            throw new BusinessRuleViolationException("Provide exactly one of bookId or movieId");
        }
        ReviewDetail review = (hasBook
                ? manageReviewsUseCase.findMineForBook(current.getId(), bookId)
                : manageReviewsUseCase.findMineForMovie(current.getId(), movieId))
                .orElseThrow(() -> new ResourceNotFoundException("No review found for this work"));
        return ResponseEntity.ok(toReview(review));
    }

    @PostMapping("/reviews")
    public ResponseEntity<ReviewDetailResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateReviewRequest request
    ) {
        User current = requireUser(user);
        ReviewDetail created = manageReviewsUseCase.create(new CreateReviewCommand(
                current.getId(),
                request.bookId(),
                request.movieId(),
                request.title(),
                request.body(),
                Boolean.TRUE.equals(request.containsSpoilers())
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(toReview(created));
    }

    @PutMapping("/reviews/{id}")
    public ResponseEntity<ReviewDetailResponse> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateReviewRequest request
    ) {
        User current = requireUser(user);
        ReviewDetail updated = manageReviewsUseCase.update(new UpdateReviewCommand(
                id,
                current.getId(),
                request.title(),
                request.body(),
                Boolean.TRUE.equals(request.containsSpoilers())
        ));
        return ResponseEntity.ok(toReview(updated));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        manageReviewsUseCase.delete(id, requireUser(user).getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reviews/{id}/likes")
    public ResponseEntity<ReviewDetailResponse> like(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(toReview(manageReviewsUseCase.like(id, requireUser(user).getId())));
    }

    @DeleteMapping("/reviews/{id}/likes")
    public ResponseEntity<ReviewDetailResponse> unlike(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(toReview(manageReviewsUseCase.unlike(id, requireUser(user).getId())));
    }

    @GetMapping("/reviews/{id}/comments")
    public ResponseEntity<List<ReviewCommentResponse>> listComments(@PathVariable Long id) {
        return ResponseEntity.ok(
                manageReviewsUseCase.listComments(id).stream().map(ReviewController::toComment).toList()
        );
    }

    @PostMapping("/reviews/{id}/comments")
    public ResponseEntity<ReviewCommentResponse> addComment(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        ReviewComment comment = manageReviewsUseCase.addComment(id, requireUser(user).getId(), request.body());
        return ResponseEntity.status(HttpStatus.CREATED).body(toComment(comment));
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<ReviewCommentResponse> updateComment(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateCommentRequest request
    ) {
        return ResponseEntity.ok(toComment(
                manageReviewsUseCase.updateComment(id, requireUser(user).getId(), request.body())
        ));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        manageReviewsUseCase.deleteComment(id, requireUser(user).getId());
        return ResponseEntity.noContent().build();
    }

    private static User requireUser(User user) {
        if (user == null || user.getId() == null) {
            throw InvalidCredentialsException.invalidLogin();
        }
        return user;
    }

    private static ReviewDetailResponse toReview(ReviewDetail review) {
        return new ReviewDetailResponse(
                review.id(),
                review.userId(),
                review.reviewerName(),
                review.bookId(),
                review.movieId(),
                review.title(),
                review.body(),
                review.containsSpoilers(),
                review.linkedScore(),
                review.likeCount(),
                review.likedByMe(),
                review.comments().stream().map(ReviewController::toComment).toList(),
                review.createdAt(),
                review.updatedAt()
        );
    }

    private static ReviewCommentResponse toComment(ReviewComment comment) {
        return new ReviewCommentResponse(
                comment.id(),
                comment.reviewId(),
                comment.userId(),
                comment.authorName(),
                comment.body(),
                comment.createdAt(),
                comment.updatedAt()
        );
    }
}
