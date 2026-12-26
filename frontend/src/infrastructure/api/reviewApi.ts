import { apiClient } from './axiosClient';
import type {
  CreateReviewPayload,
  ReviewComment,
  ReviewDetail,
  UpdateReviewPayload,
} from '@domain/review/types';

export async function fetchReviews(params: {
  bookId?: number;
  movieId?: number;
}): Promise<ReviewDetail[]> {
  const response = await apiClient.get<ReviewDetail[]>('/reviews', { params });
  return response.data;
}

export async function fetchMyReview(params: {
  bookId?: number;
  movieId?: number;
}): Promise<ReviewDetail | null> {
  try {
    const response = await apiClient.get<ReviewDetail>('/reviews/me', { params });
    return response.data;
  } catch (error: unknown) {
    if (isNotFound(error)) return null;
    throw error;
  }
}

export async function createReview(payload: CreateReviewPayload): Promise<ReviewDetail> {
  const response = await apiClient.post<ReviewDetail>('/reviews', payload);
  return response.data;
}

export async function updateReview(
  id: number,
  payload: UpdateReviewPayload,
): Promise<ReviewDetail> {
  const response = await apiClient.put<ReviewDetail>(`/reviews/${id}`, payload);
  return response.data;
}

export async function deleteReview(id: number): Promise<void> {
  await apiClient.delete(`/reviews/${id}`);
}

export async function likeReview(id: number): Promise<ReviewDetail> {
  const response = await apiClient.post<ReviewDetail>(`/reviews/${id}/likes`);
  return response.data;
}

export async function unlikeReview(id: number): Promise<ReviewDetail> {
  const response = await apiClient.delete<ReviewDetail>(`/reviews/${id}/likes`);
  return response.data;
}

export async function addComment(reviewId: number, body: string): Promise<ReviewComment> {
  const response = await apiClient.post<ReviewComment>(`/reviews/${reviewId}/comments`, { body });
  return response.data;
}

export async function updateComment(commentId: number, body: string): Promise<ReviewComment> {
  const response = await apiClient.put<ReviewComment>(`/comments/${commentId}`, { body });
  return response.data;
}

export async function deleteComment(commentId: number): Promise<void> {
  await apiClient.delete(`/comments/${commentId}`);
}

function isNotFound(error: unknown): boolean {
  return (
    typeof error === 'object' &&
    error !== null &&
    'response' in error &&
    (error as { response?: { status?: number } }).response?.status === 404
  );
}
