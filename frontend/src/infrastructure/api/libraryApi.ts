import { apiClient } from './axiosClient';
import type { LibrarySummary, SaveLibraryPayload } from '@domain/profile/types';

export async function fetchLibraries(): Promise<LibrarySummary[]> {
  const response = await apiClient.get<LibrarySummary[]>('/libraries');
  return response.data;
}

export async function createLibrary(payload: SaveLibraryPayload): Promise<LibrarySummary> {
  const response = await apiClient.post<LibrarySummary>('/libraries', payload);
  return response.data;
}

export async function updateLibrary(
  id: number,
  payload: SaveLibraryPayload,
): Promise<LibrarySummary> {
  const response = await apiClient.put<LibrarySummary>(`/libraries/${id}`, payload);
  return response.data;
}

export async function deleteLibrary(id: number): Promise<void> {
  await apiClient.delete(`/libraries/${id}`);
}

export async function addLibraryWork(
  id: number,
  work: { bookId?: number; movieId?: number },
): Promise<LibrarySummary> {
  const response = await apiClient.post<LibrarySummary>(`/libraries/${id}/items`, work);
  return response.data;
}

export async function removeLibraryWork(
  id: number,
  kind: 'BOOK' | 'MOVIE',
  workId: number,
): Promise<LibrarySummary> {
  const response = await apiClient.delete<LibrarySummary>(
    `/libraries/${id}/items/${kind.toLowerCase()}/${workId}`,
  );
  return response.data;
}

