import * as reviewApi from '@infrastructure/api/reviewApi';
import type {
  CreateReviewPayload,
  ReviewComment,
  ReviewDetail,
  UpdateReviewPayload,
} from '@domain/review/types';

export function listReviews(params: {
  bookId?: number;
  movieId?: number;
}): Promise<ReviewDetail[]> {
  return reviewApi.fetchReviews(params);
}

export function getMyReview(params: {
  bookId?: number;
  movieId?: number;
}): Promise<ReviewDetail | null> {
  return reviewApi.fetchMyReview(params);
}

export function createReview(payload: CreateReviewPayload): Promise<ReviewDetail> {
  return reviewApi.createReview(payload);
}

export function updateReview(id: number, payload: UpdateReviewPayload): Promise<ReviewDetail> {
  return reviewApi.updateReview(id, payload);
}

export function removeReview(id: number): Promise<void> {
  return reviewApi.deleteReview(id);
}

export function toggleLike(review: ReviewDetail): Promise<ReviewDetail> {
  return review.likedByMe ? reviewApi.unlikeReview(review.id) : reviewApi.likeReview(review.id);
}

export function postComment(reviewId: number, body: string): Promise<ReviewComment> {
  return reviewApi.addComment(reviewId, body);
}

export function editComment(commentId: number, body: string): Promise<ReviewComment> {
  return reviewApi.updateComment(commentId, body);
}

export function removeComment(commentId: number): Promise<void> {
  return reviewApi.deleteComment(commentId);
}

export { isAuthenticated, currentUserId } from '@infrastructure/auth/session';
