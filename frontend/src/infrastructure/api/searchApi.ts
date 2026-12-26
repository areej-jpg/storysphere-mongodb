import { apiClient } from './axiosClient';
import type { GlobalSearchResult, SearchParams } from '@domain/search/types';

/**
 * Infrastructure adapter for the global search API.
 */
export async function searchCatalog(params: SearchParams): Promise<GlobalSearchResult> {
  const response = await apiClient.get<GlobalSearchResult>('/search', {
    params: {
      q: params.q,
      size: params.size ?? 5,
      booksPage: params.booksPage ?? 0,
      moviesPage: params.moviesPage ?? 0,
      authorsPage: params.authorsPage ?? 0,
      directorsPage: params.directorsPage ?? 0,
    },
  });
  return response.data;
}
