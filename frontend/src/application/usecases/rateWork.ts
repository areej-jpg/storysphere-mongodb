import { fetchMyRating, upsertRating } from '@infrastructure/api/ratingApi';
import type { MyRating, UpsertRatingPayload, UpsertRatingResult } from '@domain/rating/types';

export { isAuthenticated } from '@infrastructure/auth/session';

export function rateWork(payload: UpsertRatingPayload): Promise<UpsertRatingResult> {
  return upsertRating(payload);
}

export function getMyRating(params: {
  bookId?: number;
  movieId?: number;
}): Promise<MyRating | null> {
  return fetchMyRating(params);
}
