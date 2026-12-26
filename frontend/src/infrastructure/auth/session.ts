const TOKEN_KEY = 'storysphere_access_token';
const USER_ID_KEY = 'storysphere_user_id';
const DISPLAY_NAME_KEY = 'storysphere_display_name';

export function getAccessToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function isAuthenticated(): boolean {
  return Boolean(getAccessToken());
}

export function currentUserId(): number | null {
  const raw = localStorage.getItem(USER_ID_KEY);
  if (!raw) return null;
  const id = Number(raw);
  return Number.isFinite(id) ? id : null;
}

export function currentDisplayName(): string | null {
  return localStorage.getItem(DISPLAY_NAME_KEY);
}

export function persistAuthSession(params: {
  accessToken: string;
  userId: number;
  displayName?: string | null;
}) {
  localStorage.setItem(TOKEN_KEY, params.accessToken);
  localStorage.setItem(USER_ID_KEY, String(params.userId));
  if (params.displayName) {
    localStorage.setItem(DISPLAY_NAME_KEY, params.displayName);
  } else {
    localStorage.removeItem(DISPLAY_NAME_KEY);
  }
}

export function clearAuthSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_ID_KEY);
  localStorage.removeItem(DISPLAY_NAME_KEY);
}
