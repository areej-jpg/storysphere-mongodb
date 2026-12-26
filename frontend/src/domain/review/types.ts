export type ReviewComment = {
  id: number;
  reviewId: number;
  userId: number;
  authorName: string;
  body: string;
  createdAt: string | null;
  updatedAt: string | null;
};

export type ReviewDetail = {
  id: number;
  userId: number;
  reviewerName: string;
  bookId: number | null;
  movieId: number | null;
  title: string | null;
  body: string;
  containsSpoilers: boolean;
  linkedScore: number | null;
  likeCount: number;
  likedByMe: boolean;
  comments: ReviewComment[];
  createdAt: string | null;
  updatedAt: string | null;
};

export type CreateReviewPayload = {
  bookId?: number | null;
  movieId?: number | null;
  title?: string | null;
  body: string;
  containsSpoilers?: boolean;
};

export type UpdateReviewPayload = {
  title?: string | null;
  body: string;
  containsSpoilers?: boolean;
};
