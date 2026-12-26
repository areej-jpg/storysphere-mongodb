package com.storysphere.domain.repository;

import com.storysphere.domain.model.ReviewComment;
import com.storysphere.domain.model.ReviewDetail;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository {

    Optional<ReviewDetail> findById(Long reviewId, Long viewerUserId);

    List<ReviewDetail> findByBook(Long bookId, Long viewerUserId);

    List<ReviewDetail> findByMovie(Long movieId, Long viewerUserId);

    Optional<ReviewDetail> findByUserAndBook(Long userId, Long bookId, Long viewerUserId);

    Optional<ReviewDetail> findByUserAndMovie(Long userId, Long movieId, Long viewerUserId);

    ReviewDetail create(
            Long userId,
            Long bookId,
            Long movieId,
            Long ratingId,
            String title,
            String body,
            boolean containsSpoilers
    );

    ReviewDetail update(Long reviewId, String title, String body, boolean containsSpoilers, Long ratingId);

    void delete(Long reviewId);

    boolean bookExists(Long bookId);

    boolean movieExists(Long movieId);

    Optional<Long> findRatingId(Long userId, Long bookId, Long movieId);

    boolean likeExists(Long reviewId, Long userId);

    void addLike(Long reviewId, Long userId);

    void removeLike(Long reviewId, Long userId);

    List<ReviewComment> findComments(Long reviewId);

    ReviewComment addComment(Long reviewId, Long userId, String body);

    Optional<ReviewComment> findCommentById(Long commentId);

    ReviewComment updateComment(Long commentId, String body);

    void deleteComment(Long commentId);
}
