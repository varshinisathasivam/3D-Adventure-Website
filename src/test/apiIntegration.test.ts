import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiClientError, apiClient, getAuthToken, setAuthToken } from '../services/apiClient';
import { useGameStore } from '../store/useGameStore';

describe('API Client & Backend Integration Store', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    window.localStorage.clear();
    setAuthToken(null);
    useGameStore.getState().resetProgress();
    useGameStore.setState({ authMode: null });
  });

  it('registers user, stores JWT, hydrates dashboard, and clears state on logout', async () => {
    const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url.endsWith('/auth/register')) {
        return new Response(
          JSON.stringify({
            token: 'jwt-test-token',
            user: {
              id: 10,
              username: 'EcoVarshini',
              email: 'eco@verdantia.test',
              role: 'USER',
              joinedAt: '2026-12-26T00:00:00Z',
            },
          }),
          { status: 201 },
        );
      }
      if (url.endsWith('/dashboard')) {
        return new Response(
          JSON.stringify({
            userId: 10,
            username: 'EcoVarshini',
            email: 'eco@verdantia.test',
            avatarSaved: false,
            xp: 80,
            level: 1,
            progressPercent: 53,
            completedMissionsCount: 1,
            totalMissionsCount: 20,
            overallRestorationPercent: 5,
            completedMissionIds: ['forest-1'],
            unlockedBadgeIds: ['first-step'],
            earnedRewardIds: ['rew-starter'],
            recentActivities: [],
            selectedWorld: 'forest',
          }),
          { status: 200 },
        );
      }
      if (url.endsWith('/avatar')) {
        return new Response(
          JSON.stringify({
            characterType: 'ranger',
            outfitColor: '#10b981',
            hairColor: '#1e293b',
            skinTone: '#f1c27d',
            hairstyle: 'short',
            accessory: 'leaf-crown',
          }),
          { status: 200 },
        );
      }
      if (url.endsWith('/settings')) {
        return new Response(
          JSON.stringify({
            soundEnabled: true,
            graphicsQuality: 'medium',
            reducedMotion: false,
          }),
          { status: 200 },
        );
      }
      if (url.endsWith('/auth/logout')) {
        return new Response(JSON.stringify({ message: 'Logged out' }), { status: 200 });
      }
      return new Response('{}', { status: 404 });
    });
    vi.stubGlobal('fetch', fetchMock);

    await useGameStore.getState().registerUser('EcoVarshini', 'eco@verdantia.test', 'StrongPass123');
    expect(getAuthToken()).toBe('jwt-test-token');
    expect(useGameStore.getState().authMode).toBe('backend');
    expect(useGameStore.getState().xp).toBe(80);
    expect(useGameStore.getState().completedMissionIds).toEqual(['forest-1']);

    await useGameStore.getState().logoutUser();
    expect(getAuthToken()).toBeNull();
    expect(useGameStore.getState().user.isAuthenticated).toBe(false);
    expect(useGameStore.getState().xp).toBe(0);
    expect(useGameStore.getState().completedMissionIds).toEqual([]);
  });

  it('clears expired JWT token on 401 Unauthorized', async () => {
    setAuthToken('expired-jwt');
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(JSON.stringify({ message: 'Unauthorized' }), { status: 401 })),
    );

    await expect(apiClient.getProfile()).rejects.toBeInstanceOf(ApiClientError);
    expect(getAuthToken()).toBeNull();
  });

  it('flags network error cleanly when backend is unavailable', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => {
        throw new TypeError('Failed to fetch');
      }),
    );

    await expect(apiClient.login('eco@verdantia.test', 'pass123')).rejects.toMatchObject({
      isNetworkError: true,
      status: 0,
    });
  });
});
