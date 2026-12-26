import { fetchBookDetail, fetchMovieDetail } from '@infrastructure/api/catalogApi';
import type { BookDetail, MovieDetail } from '@domain/catalog/types';

export function getBookDetail(id: number | string): Promise<BookDetail> {
  return fetchBookDetail(id);
}

export function getMovieDetail(id: number | string): Promise<MovieDetail> {
  return fetchMovieDetail(id);
}
