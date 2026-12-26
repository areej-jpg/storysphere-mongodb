import { apiClient } from './axiosClient';
import type { MyRating, UpsertRatingPayload, UpsertRatingResult } from '@domain/rating/types';

export async function upsertRating(payload: UpsertRatingPayload): Promise<UpsertRatingResult> {
  const response = await apiClient.put<UpsertRatingResult>('/ratings', payload);
  return response.data;
}

export async function fetchMyRating(params: {
  bookId?: number;
  movieId?: number;
}): Promise<MyRating | null> {
  try {
    const response = await apiClient.get<MyRating>('/ratings/me', { params });
    return response.data;
  } catch (error: unknown) {
    if (
      typeof error === 'object' &&
      error !== null &&
      'response' in error &&
      (error as { response?: { status?: number } }).response?.status === 404
    ) {
      return null;
    }
    throw error;
  }
}
