import { fetchDiscoveryFeed, fetchRecommendations } from '@infrastructure/api/recommendationApi';
import type { RecommendationFeed } from '@domain/recommendation/types';

export { isAuthenticated } from '@infrastructure/auth/session';

export function getRecommendations(): Promise<RecommendationFeed> {
  return fetchRecommendations();
}

export function getDiscoveryFeed(): Promise<RecommendationFeed> {
  return fetchDiscoveryFeed();
}
