import { apiClient } from './axiosClient';
import type { BookDetail, MovieDetail } from '@domain/catalog/types';

export async function fetchBookDetail(id: number | string): Promise<BookDetail> {
  const response = await apiClient.get<BookDetail>(`/books/${id}`);
  return response.data;
}

export async function fetchMovieDetail(id: number | string): Promise<MovieDetail> {
  const response = await apiClient.get<MovieDetail>(`/movies/${id}`);
  return response.data;
}
