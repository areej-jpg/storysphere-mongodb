import * as libraryApi from '@infrastructure/api/libraryApi';
import type { LibrarySummary, SaveLibraryPayload } from '@domain/profile/types';

export function getMyLibraries(): Promise<LibrarySummary[]> {
  return libraryApi.fetchLibraries();
}

export function createMyLibrary(payload: SaveLibraryPayload): Promise<LibrarySummary> {
  return libraryApi.createLibrary(payload);
}

export function updateMyLibrary(id: number, payload: SaveLibraryPayload): Promise<LibrarySummary> {
  return libraryApi.updateLibrary(id, payload);
}

export function deleteMyLibrary(id: number): Promise<void> {
  return libraryApi.deleteLibrary(id);
}

export function addWorkToLibrary(
  id: number,
  work: { bookId?: number; movieId?: number },
): Promise<LibrarySummary> {
  return libraryApi.addLibraryWork(id, work);
}

export function removeWorkFromLibrary(
  id: number,
  kind: 'BOOK' | 'MOVIE',
  workId: number,
): Promise<LibrarySummary> {
  return libraryApi.removeLibraryWork(id, kind, workId);
}

