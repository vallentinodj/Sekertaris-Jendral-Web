export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const ACCESS_TOKEN_KEY = 'immapa_access_token';
const REFRESH_TOKEN_KEY = 'immapa_refresh_token';
const USER_PROFILE_KEY = 'immapa_user_profile';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface UserProfile {
  id: number;
  username: string;
  email: string;
  fullName: string;
  role: string;
  active: boolean;
}

export const tokenStorage = {
  getAccessToken: () => localStorage.getItem(ACCESS_TOKEN_KEY),
  getRefreshToken: () => localStorage.getItem(REFRESH_TOKEN_KEY),
  getUser: (): UserProfile | null => {
    const raw = localStorage.getItem(USER_PROFILE_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as UserProfile;
    } catch {
      return null;
    }
  },
  setSession: (accessToken: string, refreshToken: string, user?: UserProfile) => {
    localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
    localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
    if (user) {
      localStorage.setItem(USER_PROFILE_KEY, JSON.stringify(user));
    }
  },
  clearSession: () => {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(USER_PROFILE_KEY);
  },
};

export function buildQueryString(params?: Record<string, unknown>): string {
  if (!params) return '';
  const searchParams = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      searchParams.append(key, String(value));
    }
  });
  const qs = searchParams.toString();
  return qs ? `?${qs}` : '';
}

async function tryRefreshToken(): Promise<string | null> {
  const refreshToken = tokenStorage.getRefreshToken();
  if (!refreshToken) return null;

  try {
    const res = await fetch(`${API_BASE_URL}/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken }),
    });
    if (!res.ok) {
      tokenStorage.clearSession();
      return null;
    }
    const payload = (await res.json()) as ApiResponse<{
      accessToken: string;
      refreshToken: string;
      user?: UserProfile;
    }>;
    if (payload.success && payload.data?.accessToken) {
      tokenStorage.setSession(
        payload.data.accessToken,
        payload.data.refreshToken || refreshToken,
        payload.data.user
      );
      return payload.data.accessToken;
    }
    return null;
  } catch {
    return null;
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit & { skipAuth?: boolean; retryOn401?: boolean } = {}
): Promise<T> {
  const { skipAuth = false, retryOn401 = true, headers, ...rest } = options;
  const reqHeaders = new Headers(headers);

  if (!reqHeaders.has('Content-Type') && rest.body && !(rest.body instanceof FormData)) {
    reqHeaders.set('Content-Type', 'application/json');
  }

  if (!skipAuth) {
    const token = tokenStorage.getAccessToken();
    if (token) {
      reqHeaders.set('Authorization', `Bearer ${token}`);
    }
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...rest,
    headers: reqHeaders,
  });

  if (response.status === 401 && !skipAuth && retryOn401) {
    const newToken = await tryRefreshToken();
    if (newToken) {
      reqHeaders.set('Authorization', `Bearer ${newToken}`);
      return apiRequest<T>(path, { ...options, retryOn401: false });
    }
  }

  const text = await response.text();
  const parsed = text ? (JSON.parse(text) as ApiResponse<T>) : null;

  if (!response.ok || (parsed && !parsed.success)) {
    throw new Error(parsed?.message || `HTTP ${response.status}: Permintaan gagal.`);
  }

  return (parsed ? parsed.data : undefined) as T;
}
