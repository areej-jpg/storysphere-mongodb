import { fetchTasteMatch } from '@infrastructure/api/tasteMatchApi';
import type { TasteMatch } from '@domain/profile/types';

export function compareTasteWith(userId: number): Promise<TasteMatch> {
  return fetchTasteMatch(userId);
}

