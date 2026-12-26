export type MyRating = {
  id: number;
  bookId: number | null;
  movieId: number | null;
  score: number;
};

export type UpsertRatingPayload = {
  bookId?: number | null;
  movieId?: number | null;
  score: number;
};

export type UpsertRatingResult = {
  id: number;
  bookId: number | null;
  movieId: number | null;
  score: number;
  created: boolean;
  summary: {
    average: number | null;
    count: number;
  };
};
