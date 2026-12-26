package com.storysphere.application.port.in;

import com.storysphere.application.dto.CreateReviewCommand;
import com.storysphere.application.dto.UpdateReviewCommand;
import com.storysphere.domain.model.ReviewComment;
import com.storysphere.domain.model.ReviewDetail;

import java.util.List;
import java.util.Optional;

public interface ManageReviewsUseCase {

    List<ReviewDetail> listForBook(Long bookId, Long viewerUserId);

    List<ReviewDetail> listForMovie(Long movieId, Long viewerUserId);

    ReviewDetail get(Long reviewId, Long viewerUserId);

    Optional<ReviewDetail> findMineForBook(Long userId, Long bookId);

    Optional<ReviewDetail> findMineForMovie(Long userId, Long movieId);

    ReviewDetail create(CreateReviewCommand command);

    ReviewDetail update(UpdateReviewCommand command);

    void delete(Long reviewId, Long userId);

    ReviewDetail like(Long reviewId, Long userId);

    ReviewDetail unlike(Long reviewId, Long userId);

    List<ReviewComment> listComments(Long reviewId);

    ReviewComment addComment(Long reviewId, Long userId, String body);

    ReviewComment updateComment(Long commentId, Long userId, String body);

    void deleteComment(Long commentId, Long userId);
}
