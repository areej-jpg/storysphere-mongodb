import { apiClient } from './axiosClient';
import type { CreateWatchPartyPayload, WatchParty, WatchPartyMessage } from '@domain/watch-party/types';

export async function fetchWatchParties(): Promise<WatchParty[]> {
  const response = await apiClient.get<WatchParty[]>('/watch-parties');
  return response.data;
}

export async function createWatchParty(payload: CreateWatchPartyPayload): Promise<WatchParty> {
  const response = await apiClient.post<WatchParty>('/watch-parties', payload);
  return response.data;
}

export async function joinWatchParty(id: number): Promise<WatchParty> {
  const response = await apiClient.post<WatchParty>(`/watch-parties/${id}/attendees`);
  return response.data;
}

export async function leaveWatchParty(id: number): Promise<WatchParty> {
  const response = await apiClient.delete<WatchParty>(`/watch-parties/${id}/attendees/me`);
  return response.data;
}

export async function postWatchPartyMessage(id: number, body: string): Promise<WatchPartyMessage> {
  const response = await apiClient.post<WatchPartyMessage>(`/watch-parties/${id}/messages`, { body });
  return response.data;
}

export async function cancelWatchParty(id: number): Promise<void> {
  await apiClient.delete(`/watch-parties/${id}`);
}
