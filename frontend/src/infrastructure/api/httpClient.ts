import { apiClient } from './axiosClient';

/**
 * Thin fetch-compatible helper kept for gradual migration.
 * Prefer {@link apiClient} for new code.
 */
export async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const method = (init?.method ?? 'GET').toUpperCase();
  const response = await apiClient.request<T>({
    url: path,
    method,
    data: init?.body,
    headers: init?.headers as Record<string, string> | undefined,
  });
  return response.data;
}
