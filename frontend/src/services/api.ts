import {getKeycloak} from '../keycloak';
import type {AchievementWithGame, GameAchievements, PlayerStats} from '../types/statistics';
import type {PrivacySettings, PublicProfileDto, UserSettings, NotificationSettings} from '../types/profile';

const PLATFORM_API_URL = import.meta.env.VITE_API_URL || '/api/platform';

export function getAuthHeaders(): HeadersInit {
    const headers: HeadersInit = {
        'Content-Type': 'application/json'
    };

    const kc = getKeycloak();
    if (kc.token) {
        headers['Authorization'] = `Bearer ${kc.token}`;
    }

    return headers;
}

export async function apiCall<T>(
    endpoint: string,
    options: RequestInit = {}
): Promise<T> {
    const response = await fetch(`${PLATFORM_API_URL}${endpoint}`, {
        ...options,
        headers: {
            ...getAuthHeaders(),
            ...options.headers
        }
    });

    if (!response.ok) {
        if (response.status === 401) {
            try {
                const kc = getKeycloak();
                if (kc && kc.login) {
                    await kc.login({redirectUri: window.location.origin});
                } else {
                    console.error('Keycloak.login not available when handling 401');
                }
            } catch (e) {
                console.error('Error invoking keycloak.login after 401', e);
            }
            throw new Error('Authentication required');
        }
        
        try {
            const errorBody = await response.json();
            const errorMessage = errorBody.message || errorBody.error || response.statusText;
            throw new Error(errorMessage);
        } catch (parseError) {
            if (parseError instanceof Error && parseError.message !== response.statusText) {
                throw parseError;
            }
            throw new Error(`API call failed: ${response.statusText}`);
        }
    }

    const contentLength = response.headers.get('content-length');
    const contentType = response.headers.get('content-type');

    if (response.status === 204 || contentLength === '0' || !contentType?.includes('application/json')) {
        return undefined as T;
    }

    const text = await response.text();
    if (!text || text.trim() === '') {
        return undefined as T;
    }

    return JSON.parse(text);
}

interface UserProfile {
    id: string;
    username: string;
    email: string;
    displayName?: string;
    display_name?: string;
    firstName?: string;
    lastName?: string;
    avatarUrl?: string;
    bio?: string;
}

interface Game {
    id: string;
    name: string;
    description?: string;
}

interface Friend {
    id: string;
    username: string;
}

export interface Achievement {
    achievementId: string;
    profileId: string;
    gameId: string;
    achievementCode: string;
    description: string | null;
    unlockedAt: string;
}

export interface AvailableAchievement {
    code: string;
    name: string;
    description: string;
}

interface Analytics {
    [key: string]: unknown;
}

export interface GameRegistrationResponse {
    gameId?: string;
    name?: string;
    status?: string;
    message?: string;
}

export interface AchievementDefinition {
    code: string;
    name: string;
    description: string;
}

export interface GameCatalogEntry {
    gameId: string;
    name: string;
    description: string;
    version: string;
    iconUrl?: string;
    gameUrl: string;
    status: string;
    registeredAt: string;
    lastHeartbeat: string;
    isOnline: boolean;
    achievements?: AchievementDefinition[];
    currentPlayersCount: number;
    price?: number;
    currency?: string;
}

export const api = {
    getProfile: () => {
        return apiCall<UserProfile>('/profile/me');
    },
    getProfileById: (id: string) => {
        return apiCall<PublicProfileDto>(`/profile/${id}`);
    },
    getProfileByUsername: (username: string) => {
        return apiCall<PublicProfileDto>(`/profile/user/${username}`);
    },
    updateProfile: (data: { displayName?: string; avatarUrl?: string; bio?: string }) => {
        return apiCall<UserProfile>('/profile/me', {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },
    getPrivacySettings: () => {
        return apiCall<PrivacySettings>('/profile/me/privacy');
    },
    updatePrivacySettings: (settings: PrivacySettings) => {
        return apiCall<PrivacySettings>('/profile/me/privacy', {
            method: 'PUT',
            body: JSON.stringify(settings)
        });
    },

    getUserSettings: () => {
        return apiCall<UserSettings>('/settings/me');
    },
    updateUserSettings: (settings: Partial<UserSettings>) => {
        return apiCall<UserSettings>('/settings/me', {
            method: 'PUT',
            body: JSON.stringify(settings)
        });
    },
    updateNotificationSettings: (settings: NotificationSettings) => {
        return apiCall<UserSettings>('/settings/me/notifications', {
            method: 'PUT',
            body: JSON.stringify(settings)
        });
    },

    getAvailableGames: () => {
        return apiCall<Game[]>('/games/available');
    },
    
    getAllGames: (params?: {
        search?: string;
        sortBy?: string;
        sortOrder?: 'asc' | 'desc';
        page?: number;
        pageSize?: number;
    }) => {
        const queryParams = new URLSearchParams();
        if (params?.search) queryParams.append('search', params.search);
        if (params?.sortBy) queryParams.append('sortBy', params.sortBy);
        if (params?.sortOrder) queryParams.append('sortOrder', params.sortOrder);
        if (params?.page !== undefined) queryParams.append('page', params.page.toString());
        if (params?.pageSize !== undefined) queryParams.append('pageSize', params.pageSize.toString());
        
        const query = queryParams.toString();
        return apiCall<GameCatalogEntry[]>(`/games${query ? `?${query}` : ''}`);
    },
    getActiveGames: (params?: {
        search?: string;
        sortBy?: string;
        sortOrder?: 'asc' | 'desc';
        page?: number;
        pageSize?: number;
    }) => {
        const queryParams = new URLSearchParams();
        if (params?.search) queryParams.append('search', params.search);
        if (params?.sortBy) queryParams.append('sortBy', params.sortBy);
        if (params?.sortOrder) queryParams.append('sortOrder', params.sortOrder);
        if (params?.page !== undefined) queryParams.append('page', params.page.toString());
        if (params?.pageSize !== undefined) queryParams.append('pageSize', params.pageSize.toString());
        
        const query = queryParams.toString();
        return apiCall<GameCatalogEntry[]>(`/games/active${query ? `?${query}` : ''}`);
    },
    getGameRules: async (gameId: string): Promise<string | null> => {
        try {
            const res = await fetch(`${PLATFORM_API_URL}/games/${gameId}/rules`, { headers: getAuthHeaders() });
            if (!res.ok) {
                if (res.status === 401) { const kc = getKeycloak(); if (kc?.login) await kc.login({ redirectUri: window.location.origin }); }
                return null;
            }
            const text = (await res.text()).trim();
            return text || null;
        } catch {
            return null;
        }
    },
    getGameById: (gameId: string) => {
        return apiCall<GameCatalogEntry>(`/games/${gameId}`);
    },
    registerGame: (data: {
        name: string;
        description: string;
        version: string;
        iconUrl?: string;
        gameUrl: string;
        achievements?: string[];
    }) => {
        return apiCall<GameRegistrationResponse>('/games/register', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    startGame: (gameId: string) => {
        return apiCall<void>(`/games/${gameId}/play`, {
            method: 'POST'
        });
    },

    joinLobby: (gameId: string) => {
        return apiCall<void>(`/lobby/${gameId}/join`, {
            method: 'POST'
        });
    },

    getFriends: () => {
        return apiCall<Friend[]>('/friends');
    },
    addFriend: (username: string) => {
        return apiCall<void>(`/friends/${username}`, {
            method: 'POST'
        });
    },

    searchUsers: (query: string, limit: number = 10) => {
        return apiCall<UserProfile[]>(`/profile/search?query=${encodeURIComponent(query)}&limit=${limit}`);
    },

    getAchievements: () => {
        return apiCall<Achievement[]>('/achievements/me');
    },

    getAchievementsForGame: (gameId: string) => {
        return apiCall<{
            unlocked: Achievement[];
            available: AvailableAchievement[];
        }>(`/achievements/me/game/${gameId}/with-available`);
    },

    getAnalytics: () => {
        return apiCall<Analytics>('/admin/analytics');
    },

    getMyStatistics: () => {
        return apiCall<PlayerStats>('/statistics/me');
    },

    getProfileStatistics: (profileId: string) => {
        return apiCall<PlayerStats>(`/statistics/profile/${profileId}`);
    },

    getMyAchievementsByGame: () => {
        return apiCall<GameAchievements[]>('/statistics/me/achievements');
    },

    getProfileAchievementsByGame: (profileId: string) => {
        return apiCall<GameAchievements[]>(`/statistics/profile/${profileId}/achievements`);
    },

    getAllMyAchievements: () => {
        return apiCall<AchievementWithGame[]>('/statistics/me/achievements/all');
    },

    getAllProfileAchievements: (profileId: string) => {
        return apiCall<AchievementWithGame[]>(`/statistics/profile/${profileId}/achievements/all`);
    }
};