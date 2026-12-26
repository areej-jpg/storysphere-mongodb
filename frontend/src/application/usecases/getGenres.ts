import { fetchGenres } from '@infrastructure/api/genreApi';
import type { ProfileGenre } from '@domain/profile/types';

export function listGenres(): Promise<ProfileGenre[]> {
  return fetchGenres();
}
