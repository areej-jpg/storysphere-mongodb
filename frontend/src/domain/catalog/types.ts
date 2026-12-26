export type PersonCredit = {
  id: number;
  name: string;
};

export type Genre = {
  id: number;
  name: string;
};

export type RatingSummary = {
  average: number | null;
  count: number;
};

export type Review = {
  id: number;
  reviewerName: string;
  title: string | null;
  body: string;
  linkedScore: number | null;
  createdAt: string | null;
};

export type Adaptation = {
  id: number;
  bookId: number;
  bookTitle: string;
  bookCoverUrl: string | null;
  bookYear: number | null;
  movieId: number;
  movieTitle: string;
  moviePosterUrl: string | null;
  movieYear: number | null;
  adaptationType: string;
  fidelityNotes: string | null;
  adaptedYear: number | null;
};

export type RelatedWork = {
  id: number;
  kind: 'BOOK' | 'MOVIE' | string;
  title: string;
  imageUrl: string | null;
  year: number | null;
};

export type BookDetail = {
  id: number;
  title: string;
  subtitle: string | null;
  synopsis: string | null;
  coverImageUrl: string | null;
  publicationYear: number | null;
  publisher: string | null;
  authors: PersonCredit[];
  genres: Genre[];
  rating: RatingSummary;
  reviews: Review[];
  adaptations: Adaptation[];
  recommendations: RelatedWork[];
};

export type MovieDetail = {
  id: number;
  title: string;
  originalTitle: string | null;
  synopsis: string | null;
  posterImageUrl: string | null;
  releaseYear: number | null;
  runtimeMinutes: number | null;
  directors: PersonCredit[];
  genres: Genre[];
  rating: RatingSummary;
  reviews: Review[];
  adaptations: Adaptation[];
  recommendations: RelatedWork[];
};
