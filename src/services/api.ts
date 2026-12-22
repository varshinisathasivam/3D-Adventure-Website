import { AvatarConfig, GameSettings, WorldId } from '../types';

const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
).replace(/\/+$/, '');

export const TOKEN_STORAGE_KEY = 'verdantia-jwt-token';

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export function getStoredToken(): string | null {
  try {
    return localStorage.getItem(TOKEN_STORAGE_KEY);
  } catch {
    return null;
  }
}

export function setStoredToken(token: string | null): void {
  try {
    if (token) {
      localStorage.setItem(TOKEN_STORAGE_KEY, token);
    } else {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
    }
  } catch {
    // Ignore storage quota errors
  }
}

let onUnauthorizedHandler: (() => void) | null = null;
export function registerUnauthorizedHandler(handler: () => void): void {
  onUnauthorizedHandler = handler;
}

async function request<T>(
  path: string,
  options: RequestInit = {},
  requireAuth = true,
): Promise<T> {
  const token = getStoredToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...((options.headers as Record<string, string>) ?? {}),
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  } else if (requireAuth) {
    throw new ApiError(401, 'Authentication required.');
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
  });

  if (response.status === 401 && requireAuth && onUnauthorizedHandler) {
    setStoredToken(null);
    onUnauthorizedHandler();
  }

  const text = await response.text();
  const payload = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const message =
      (payload && typeof payload.message === 'string' && payload.message) ||
      `Request failed (${response.status})`;
    throw new ApiError(response.status, message);
  }

  return payload as T;
}

// ---- Response types matching Spring Boot DTOs ----
export interface BackendAuthResponse {
  token: string;
  user: {
    id: number;
    username: string;
    email: string;
    role: string;
    joinedAt: string;
  };
}

export interface BackendDashboardResponse {
  user: {
    id: number;
    username: string;
    email: string;
    role: string;
    joinedAt: string;
  };
  avatar: AvatarConfig;
  avatarSaved: boolean;
  settings: GameSettings;
  xp: number;
  level: number;
  progressPercent: number;
  completedMissionsCount: number;
  totalMissionsCount: number;
  overallRestorationPercent: number;
  completedMissionIds: string[];
  unlockedBadgeIds: string[];
  earnedRewardIds: string[];
  recentActivities: Array<{
    id: number;
    type: 'mission' | 'badge' | 'level' | 'avatar' | 'world';
    title: string;
    detail: string;
    xpEarned?: number;
    timestamp: string;
  }>;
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
  sender: 'user' | 'companion';
  text: string;
  actionTip?: string;
  createdAt: string;
}

export const api = {
  health: () => request<{ status: string }>('/health', {}, false),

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

  getDashboard: () => request<BackendDashboardResponse>('/dashboard'),

  updateProfile: (username: string, selectedWorld?: WorldId) =>
    request('/profile', {
      method: 'PUT',
      body: JSON.stringify({ username, selectedWorld }),
    }),

  updateAvatar: (avatar: AvatarConfig) =>
    request<AvatarConfig>('/avatar', {
      method: 'PUT',
      body: JSON.stringify(avatar),
    }),

  updateSettings: (settings: GameSettings) =>
    request<GameSettings>('/settings', {
      method: 'PUT',
      body: JSON.stringify(settings),
    }),

  submitMission: (missionId: string, answers: Record<string, number>) =>
    request<BackendMissionSubmitResponse>(`/missions/${missionId}/submit`, {
      method: 'POST',
      body: JSON.stringify({ answers }),
    }),

  resetProgress: () => request<{ message: string }>('/progress/reset', { method: 'POST' }),

  getLeaderboard: (period: 'weekly' | 'overall') =>
    request<BackendLeaderboardEntry[]>(`/leaderboard?period=${period}`, {}, false),

  getCompanionHistory: () => request<BackendCompanionMessage[]>('/companion/history'),

  saveCompanionMessage: (sender: 'user' | 'companion', text: string, actionTip?: string) =>
    request<BackendCompanionMessage>('/companion/history', {
      method: 'POST',
      body: JSON.stringify({ sender, text, actionTip }),
    }),

  clearCompanionHistory: () =>
    request<{ message: string }>('/companion/history', { method: 'DELETE' }),
};
