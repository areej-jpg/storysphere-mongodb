import { apiClient } from './axiosClient';
import type { ProfileGenre } from '@domain/profile/types';

export async function fetchGenres(): Promise<ProfileGenre[]> {
  const response = await apiClient.get<ProfileGenre[]>('/genres');
  return response.data;
}

