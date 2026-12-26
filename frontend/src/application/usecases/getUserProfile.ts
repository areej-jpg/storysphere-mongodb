import * as profileApi from '@infrastructure/api/profileApi';
import type { UpdateProfilePayload, UserProfile } from '@domain/profile/types';

export function getMyProfile(): Promise<UserProfile> {
  return profileApi.fetchMyProfile();
}

export function getUserProfile(userId: number): Promise<UserProfile> {
  return profileApi.fetchUserProfile(userId);
}

export function saveMyProfile(payload: UpdateProfilePayload): Promise<UserProfile> {
  return profileApi.updateMyProfile(payload);
}

export function followProfile(userId: number): Promise<UserProfile> {
  return profileApi.followUser(userId);
}

export function unfollowProfile(userId: number): Promise<UserProfile> {
  return profileApi.unfollowUser(userId);
}
