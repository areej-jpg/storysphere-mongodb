import { searchCatalog } from '@infrastructure/api/searchApi';
import type { GlobalSearchResult, SearchParams } from '@domain/search/types';

/**
 * Application use case: run a categorized catalog search.
 */
export async function executeCatalogSearch(
  params: SearchParams,
): Promise<GlobalSearchResult> {
  const query = params.q.trim();
  if (!query) {
    return {
      query: '',
      size: params.size ?? 5,
      books: emptyPage(params.booksPage ?? 0, params.size ?? 5),
      movies: emptyPage(params.moviesPage ?? 0, params.size ?? 5),
      authors: emptyPage(params.authorsPage ?? 0, params.size ?? 5),
      directors: emptyPage(params.directorsPage ?? 0, params.size ?? 5),
    };
  }
  return searchCatalog({ ...params, q: query });
}

function emptyPage(page: number, size: number) {
  return {
    items: [],
    page,
    size,
    totalElements: 0,
    totalPages: 0,
  };
}
