import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import {
  clearAuthSession,
  currentDisplayName,
  currentUserId,
  getAccessToken,
  isAuthenticated,
  persistAuthSession,
} from './session';

const storage = new Map<string, string>();

const localStorageMock = {
  getItem: (key: string) => storage.get(key) ?? null,
  setItem: (key: string, value: string) => storage.set(key, value),
  removeItem: (key: string) => storage.delete(key),
};

describe('authentication session storage', () => {
  beforeEach(() => {
    storage.clear();
    vi.stubGlobal('localStorage', localStorageMock);
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('persists and reads a signed-in user session', () => {
    persistAuthSession({
      accessToken: 'test-token',
      userId: 42,
      displayName: 'Reader',
    });

    expect(getAccessToken()).toBe('test-token');
    expect(isAuthenticated()).toBe(true);
    expect(currentUserId()).toBe(42);
    expect(currentDisplayName()).toBe('Reader');
  });

  it('clears session details when signing out', () => {
    persistAuthSession({
      accessToken: 'test-token',
      userId: 42,
      displayName: 'Reader',
    });

    clearAuthSession();

    expect(getAccessToken()).toBeNull();
    expect(isAuthenticated()).toBe(false);
    expect(currentUserId()).toBeNull();
    expect(currentDisplayName()).toBeNull();
  });

  it('treats a malformed stored user ID as unavailable', () => {
    storage.set('storysphere_user_id', 'not-a-number');

    expect(currentUserId()).toBeNull();
  });
});
