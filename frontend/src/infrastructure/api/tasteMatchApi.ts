import { apiClient } from './axiosClient';
import type { TasteMatch } from '@domain/profile/types';

export async function fetchTasteMatch(userId: number): Promise<TasteMatch> {
  const response = await apiClient.get<TasteMatch>(`/users/${userId}/taste-match`);
  return response.data;
}

