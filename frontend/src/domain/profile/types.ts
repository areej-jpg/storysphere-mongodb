export type ProfileGenre = {
  id: number;
  name: string;
};

export type ProfileStats = {
  booksRated: number;
  moviesRated: number;
  reviewsWritten: number;
  listsCount: number;
  followersCount: number;
  followingCount: number;
};

export type ProfileSphereNode = {
  workId: number;
  kind: 'BOOK' | 'MOVIE' | string;
  title: string;
  creator: string | null;
  synopsis: string | null;
  imageUrl: string | null;
};

export type ProfileRecentReview = {
  reviewId: number;
  workId: number;
  kind: 'BOOK' | 'MOVIE' | string;
  workTitle: string;
  coverUrl: string | null;
  title: string | null;
  body: string;
  createdAt: string | null;
};

export type ProfileUser = {
  id: number;
  username: string;
  displayName: string | null;
  avatarUrl: string | null;
};

export type LibraryItemPreview = {
  workId: number;
  kind: 'BOOK' | 'MOVIE' | string;
  title: string;
  imageUrl: string | null;
};

export type LibrarySummary = {
  id: number;
  name: string;
  description: string | null;
  isPublic: boolean;
  itemCount: number;
  previewItems: LibraryItemPreview[];
};

export type SaveLibraryPayload = {
  name: string;
  description: string;
  isPublic: boolean;
};

export type TasteMatchWork = {
  id: number;
  kind: 'BOOK' | 'MOVIE' | string;
  title: string;
  imageUrl: string | null;
  year: number | null;
  yourScore: number;
  theirScore: number;
};

export type TasteMatch = {
  userId: number;
  displayName: string;
  matchPercent: number;
  yourRatedCount: number;
  theirRatedCount: number;
  sharedWorks: TasteMatchWork[];
  sharedGenres: ProfileGenre[];
};

export type UserProfile = {
  id: number;
  username: string;
  displayName: string | null;
  bio: string | null;
  avatarUrl: string | null;
  isOwnProfile: boolean;
  isFollowing: boolean;
  favoriteGenres: ProfileGenre[];
  stats: ProfileStats;
  sphereNodes: ProfileSphereNode[];
  recentReviews: ProfileRecentReview[];
  followers: ProfileUser[];
  following: ProfileUser[];
  lists: LibrarySummary[];
};

export type UpdateProfilePayload = {
  bio?: string | null;
  avatarUrl?: string | null;
  favoriteGenreIds?: number[];
};
