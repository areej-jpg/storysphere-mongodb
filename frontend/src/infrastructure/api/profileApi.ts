import { apiClient } from './axiosClient';
import type { UpdateProfilePayload, UserProfile } from '@domain/profile/types';

export async function fetchMyProfile(): Promise<UserProfile> {
  const response = await apiClient.get<UserProfile>('/users/me/profile');
  return response.data;
}

export async function fetchUserProfile(userId: number): Promise<UserProfile> {
  const response = await apiClient.get<UserProfile>(`/users/${userId}/profile`);
  return response.data;
}

export async function updateMyProfile(payload: UpdateProfilePayload): Promise<UserProfile> {
  const response = await apiClient.put<UserProfile>('/users/me/profile', payload);
  return response.data;
}

export async function followUser(userId: number): Promise<UserProfile> {
  const response = await apiClient.post<UserProfile>(`/users/${userId}/follow`);
  return response.data;
}

export async function unfollowUser(userId: number): Promise<UserProfile> {
  const response = await apiClient.delete<UserProfile>(`/users/${userId}/follow`);
  return response.data;
}
