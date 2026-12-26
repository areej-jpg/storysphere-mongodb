export type RecommendationItem = {
  id: number;
  kind: 'BOOK' | 'MOVIE' | string;
  title: string;
  imageUrl: string | null;
  year: number | null;
  reason: string;
  strategy: string;
  score: number;
};

export type RecommendationFeed = {
  forYou: RecommendationItem[];
  byGenre: RecommendationItem[];
  byAuthors: RecommendationItem[];
  byDirectors: RecommendationItem[];
  fromSimilarUsers: RecommendationItem[];
};
