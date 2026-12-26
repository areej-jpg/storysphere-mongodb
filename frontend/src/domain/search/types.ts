export type SearchCategory = 'BOOK' | 'MOVIE' | 'AUTHOR' | 'DIRECTOR';

export type SearchHit = {
  id: number;
  category: SearchCategory;
  title: string;
  subtitle: string | null;
  year: number | null;
};

export type SearchPage = {
  items: SearchHit[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

export type GlobalSearchResult = {
  query: string;
  size: number;
  books: SearchPage;
  movies: SearchPage;
  authors: SearchPage;
  directors: SearchPage;
};

export type SearchParams = {
  q: string;
  size?: number;
  booksPage?: number;
  moviesPage?: number;
  authorsPage?: number;
  directorsPage?: number;
};

export type SearchCategoryKey = 'books' | 'movies' | 'authors' | 'directors';
