import { apiClient } from './axiosClient';
import type { RecommendationFeed } from '@domain/recommendation/types';

export async function fetchRecommendations(): Promise<RecommendationFeed> {
  const response = await apiClient.get<RecommendationFeed>('/recommendations');
  return response.data;
}

export async function fetchDiscoveryFeed(): Promise<RecommendationFeed> {
  const response = await apiClient.get<RecommendationFeed>('/recommendations/discover');
  return response.data;
}
