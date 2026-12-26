package com.storysphere.application.service;

import com.storysphere.application.dto.CreateReviewCommand;
import com.storysphere.application.dto.UpdateReviewCommand;
import com.storysphere.application.port.in.ManageReviewsUseCase;
import com.storysphere.domain.exception.BusinessRuleViolationException;
import com.storysphere.domain.exception.DuplicateResourceException;
import com.storysphere.domain.exception.ResourceNotFoundException;
import com.storysphere.domain.model.ReviewComment;
import com.storysphere.domain.model.ReviewDetail;
import com.storysphere.domain.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService implements ManageReviewsUseCase {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public List<ReviewDetail> listForBook(Long bookId, Long viewerUserId) {
        if (!reviewRepository.bookExists(bookId)) {
            throw new ResourceNotFoundException("Book not found: " + bookId);
        }
        return reviewRepository.findByBook(bookId, viewerUserId);
    }

    @Override
    public List<ReviewDetail> listForMovie(Long movieId, Long viewerUserId) {
        if (!reviewRepository.movieExists(movieId)) {
            throw new ResourceNotFoundException("Movie not found: " + movieId);
        }
        return reviewRepository.findByMovie(movieId, viewerUserId);
    }

    @Override
    public ReviewDetail get(Long reviewId, Long viewerUserId) {
        return reviewRepository.findById(reviewId, viewerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + reviewId));
    }

    @Override
    public Optional<ReviewDetail> findMineForBook(Long userId, Long bookId) {
        return reviewRepository.findByUserAndBook(userId, bookId, userId);
    }

    @Override
    public Optional<ReviewDetail> findMineForMovie(Long userId, Long movieId) {
        return reviewRepository.findByUserAndMovie(userId, movieId, userId);
    }

    @Override
    public ReviewDetail create(CreateReviewCommand command) {
        String body = requireBody(command.body());
        Target target = resolveTarget(command.bookId(), command.movieId());

        Optional<ReviewDetail> existing = target.bookId() != null
                ? reviewRepository.findByUserAndBook(command.userId(), target.bookId(), command.userId())
                : reviewRepository.findByUserAndMovie(command.userId(), target.movieId(), command.userId());
        if (existing.isPresent()) {
            throw new DuplicateResourceException("You already reviewed this work. Edit your existing review instead.");
        }

        Long ratingId = reviewRepository.findRatingId(command.userId(), target.bookId(), target.movieId()).orElse(null);
        return reviewRepository.create(
                command.userId(),
                target.bookId(),
                target.movieId(),
                ratingId,
                blankToNull(command.title()),
                body,
                command.containsSpoilers()
        );
    }

    @Override
    public ReviewDetail update(UpdateReviewCommand command) {
        ReviewDetail current = requireOwnedReview(command.reviewId(), command.userId());
        String body = requireBody(command.body());
        Long ratingId = reviewRepository
                .findRatingId(command.userId(), current.bookId(), current.movieId())
                .orElse(null);
        return reviewRepository.update(
                command.reviewId(),
                blankToNull(command.title()),
                body,
                command.containsSpoilers(),
                ratingId
        );
    }

    @Override
    public void delete(Long reviewId, Long userId) {
        requireOwnedReview(reviewId, userId);
        reviewRepository.delete(reviewId);
    }

    @Override
    public ReviewDetail like(Long reviewId, Long userId) {
        requireReview(reviewId);
        reviewRepository.addLike(reviewId, userId);
        return get(reviewId, userId);
    }

    @Override
    public ReviewDetail unlike(Long reviewId, Long userId) {
        requireReview(reviewId);
        reviewRepository.removeLike(reviewId, userId);
        return get(reviewId, userId);
    }

    @Override
    public List<ReviewComment> listComments(Long reviewId) {
        requireReview(reviewId);
        return reviewRepository.findComments(reviewId);
    }

    @Override
    public ReviewComment addComment(Long reviewId, Long userId, String body) {
        requireReview(reviewId);
        return reviewRepository.addComment(reviewId, userId, requireBody(body));
    }

    @Override
    public ReviewComment updateComment(Long commentId, Long userId, String body) {
        ReviewComment comment = reviewRepository.findCommentById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found: " + commentId));
        if (!comment.userId().equals(userId)) {
            throw new BusinessRuleViolationException("You can only edit your own comments");
        }
        return reviewRepository.updateComment(commentId, requireBody(body));
    }

    @Override
    public void deleteComment(Long commentId, Long userId) {
        ReviewComment comment = reviewRepository.findCommentById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found: " + commentId));
        if (!comment.userId().equals(userId)) {
            throw new BusinessRuleViolationException("You can only delete your own comments");
        }
        reviewRepository.deleteComment(commentId);
    }

    private ReviewDetail requireOwnedReview(Long reviewId, Long userId) {
        ReviewDetail review = requireReview(reviewId);
        if (!review.userId().equals(userId)) {
            throw new BusinessRuleViolationException("You can only modify your own reviews");
        }
        return review;
    }

    private ReviewDetail requireReview(Long reviewId) {
        return reviewRepository.findById(reviewId, null)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + reviewId));
    }

    private Target resolveTarget(Long bookId, Long movieId) {
        boolean hasBook = bookId != null;
        boolean hasMovie = movieId != null;
        if (hasBook == hasMovie) {
            throw new BusinessRuleViolationException("Provide exactly one of bookId or movieId");
        }
        if (hasBook) {
            if (!reviewRepository.bookExists(bookId)) {
                throw new ResourceNotFoundException("Book not found: " + bookId);
            }
            return new Target(bookId, null);
        }
        if (!reviewRepository.movieExists(movieId)) {
            throw new ResourceNotFoundException("Movie not found: " + movieId);
        }
        return new Target(null, movieId);
    }

    private static String requireBody(String body) {
        if (body == null || body.isBlank()) {
            throw new BusinessRuleViolationException("Review body is required");
        }
        return body.trim();
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record Target(Long bookId, Long movieId) {
    }
}
