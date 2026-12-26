/// <reference types="vite/client" />

import { AvatarConfig, GameSettings, WorldId } from '../types';

const TOKEN_STORAGE_KEY = 'verdantia-auth-token';

export const API_BASE_URL: string =
  (import.meta.env.VITE_API_BASE_URL as string | undefined)?.replace(/\/+$/, '') ||
  'http://localhost:8080/api';

export class ApiClientError extends Error {
  readonly status: number;
  readonly isNetworkError: boolean;

  constructor(message: string, status = 0, isNetworkError = false) {
    super(message);
    this.name = 'ApiClientError';
    this.status = status;
    this.isNetworkError = isNetworkError;
  }
}

export function getAuthToken(): string | null {
  try {
    return window.localStorage.getItem(TOKEN_STORAGE_KEY);
  } catch {
    return null;
  }
}

export function setAuthToken(token: string | null): void {
  try {
    if (token) {
      window.localStorage.setItem(TOKEN_STORAGE_KEY, token);
    } else {
      window.localStorage.removeItem(TOKEN_STORAGE_KEY);
    }
  } catch {
    // Ignore storage errors in restricted contexts
  }
}

let onUnauthorizedCallback: (() => void) | null = null;

export function registerUnauthorizedHandler(handler: (() => void) | null): void {
  onUnauthorizedCallback = handler;
}

async function request<T>(path: string, init: RequestInit = {}, auth = true): Promise<T> {
  const headers = new Headers(init.headers ?? {});
  if (!headers.has('Content-Type') && init.body !== undefined) {
    headers.set('Content-Type', 'application/json');
  }
  if (auth) {
    const token = getAuthToken();
    if (token) {
      headers.set('Authorization', `Bearer ${token}`);
    }
  }

  let res: Response;
  try {
    res = await fetch(`${API_BASE_URL}${path}`, {
      ...init,
      headers,
    });
  } catch {
    throw new ApiClientError(
      'Unable to reach the VERDANTIA backend server. Please check that the Spring Boot API is running.',
      0,
      true,
    );
  }

  const text = await res.text();
  let parsed: Record<string, unknown> | null = null;
  if (text) {
    try {
      parsed = JSON.parse(text) as Record<string, unknown>;
    } catch {
      parsed = null;
    }
  }

  if (!res.ok) {
    if (res.status === 401 && auth && getAuthToken()) {
      setAuthToken(null);
      onUnauthorizedCallback?.();
    }
    const msg =
      (parsed && typeof parsed.message === 'string' && parsed.message) ||
      `Request failed with status ${res.status}`;
    throw new ApiClientError(msg, res.status, false);
  }

  return (parsed as unknown as T) ?? ({} as T);
}

export interface BackendAuthUser {
  id: number;
  username: string;
  email: string;
  role: string;
  joinedAt: string;
}

export interface BackendAuthResponse {
  token: string;
  user: BackendAuthUser;
}

export interface BackendProfile {
  userId: number;
  username: string;
  email: string;
  bio: string | null;
  selectedWorld: WorldId;
  avatarSaved: boolean;
}

export interface BackendActivity {
  id: number;
  type: 'mission' | 'badge' | 'reward' | 'level' | 'avatar' | 'world';
  title: string;
  detail: string;
  xpEarned: number | null;
  timestamp: string;
}

export interface BackendDashboard {
  userId: number;
  username: string;
  email: string;
  avatarSaved: boolean;
  xp: number;
  level: number;
  progressPercent: number;
  completedMissionsCount: number;
  totalMissionsCount: number;
  overallRestorationPercent: number;
  completedMissionIds: string[];
  unlockedBadgeIds: string[];
  earnedRewardIds: string[];
  recentActivities: BackendActivity[];
  selectedWorld: WorldId;
}

export interface BackendMissionSubmitResponse {
  passed: boolean;
  alreadyCompleted: boolean;
  score: number;
  totalQuestions: number;
  xpAwarded: number;
  totalXp: number;
  level: number;
  leveledUp: boolean;
  newlyUnlockedBadges: string[];
  newlyEarnedRewards: string[];
  questionResults: {
    questionId: string;
    correct: boolean;
    correctIndex: number;
    explanation: string;
  }[];
}

export interface BackendLeaderboardEntry {
  rank: number;
  userId: number;
  username: string;
  avatarColor: string;
  characterType: AvatarConfig['characterType'];
  level: number;
  weeklyXp: number;
  overallXp: number;
  missionsCompleted: number;
  isCurrentUser: boolean;
}

export interface BackendCompanionMessage {
  id: number;
  sender: 'user' | 'assistant';
  text: string;
  actionTip: string | null;
  createdAt: string;
}

export const apiClient = {
  health: () => request<{ status: string; service: string }>('/health', { method: 'GET' }, false),

  register: (username: string, email: string, password: string) =>
    request<BackendAuthResponse>(
      '/auth/register',
      { method: 'POST', body: JSON.stringify({ username, email, password }) },
      false,
    ),

  login: (email: string, password: string) =>
    request<BackendAuthResponse>(
      '/auth/login',
      { method: 'POST', body: JSON.stringify({ email, password }) },
      false,
    ),

  logout: () => request<{ message: string }>('/auth/logout', { method: 'POST' }, false),

  me: () => request<BackendAuthUser>('/auth/me', { method: 'GET' }),

  getProfile: () => request<BackendProfile>('/profile', { method: 'GET' }),

  updateProfile: (username: string, bio?: string | null, selectedWorld?: WorldId) =>
    request<BackendProfile>('/profile', {
      method: 'PUT',
      body: JSON.stringify({ username, bio: bio ?? null, selectedWorld }),
    }),

  getAvatar: () => request<AvatarConfig>('/avatar', { method: 'GET' }),

  updateAvatar: (avatar: AvatarConfig) =>
    request<AvatarConfig>('/avatar', {
      method: 'PUT',
      body: JSON.stringify(avatar),
    }),

  getSettings: () => request<GameSettings>('/settings', { method: 'GET' }),

  updateSettings: (settings: GameSettings) =>
    request<GameSettings>('/settings', {
      method: 'PUT',
      body: JSON.stringify(settings),
    }),

  getDashboard: () => request<BackendDashboard>('/dashboard', { method: 'GET' }),

  resetProgress: () => request<BackendDashboard>('/progress/reset', { method: 'POST' }),

  submitMission: (missionId: string, answers: Record<string, number>) =>
    request<BackendMissionSubmitResponse>(`/missions/${encodeURIComponent(missionId)}/submit`, {
      method: 'POST',
      body: JSON.stringify({ answers }),
    }),

  getLeaderboard: (period: 'weekly' | 'overall') =>
    request<BackendLeaderboardEntry[]>(`/leaderboard?period=${period}`, { method: 'GET' }),

  getCompanionHistory: () =>
    request<BackendCompanionMessage[]>('/companion/history', { method: 'GET' }),

  saveCompanionMessage: (sender: 'user' | 'assistant', text: string, actionTip?: string | null) =>
    request<BackendCompanionMessage>('/companion/history', {
      method: 'POST',
      body: JSON.stringify({ sender, text, actionTip: actionTip ?? null }),
    }),

  clearCompanionHistory: () =>
    request<{ message: string }>('/companion/history', { method: 'DELETE' }),
};
