import {getKeycloak} from '../keycloak';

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

interface Achievement {
    id: string;
    name: string;
    description?: string;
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
    achievements?: string[];
}

export const api = {
    getProfile: () => apiCall<UserProfile>('/profile/me'),
    getProfileById: (id: string) => apiCall<UserProfile>(`/profile/${id}`),
    updateProfile: (data: { displayName?: string; avatarUrl?: string; bio?: string }) => apiCall<UserProfile>('/profile/me', {
        method: 'PUT',
        body: JSON.stringify(data)
    }),

    getAvailableGames: () => apiCall<Game[]>('/games/available'),
    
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
    getGameById: (gameId: string) => apiCall<GameCatalogEntry>(`/games/${gameId}`),
    registerGame: (data: {
        name: string;
        description: string;
        version: string;
        iconUrl?: string;
        gameUrl: string;
        achievements?: string[];
    }) => apiCall<GameRegistrationResponse>('/games/register', {
        method: 'POST',
        body: JSON.stringify(data)
    }),
    
    startGame: (gameId: string) => apiCall<void>(`/games/${gameId}/play`, {
        method: 'POST'
    }),

    joinLobby: (gameId: string) => apiCall<void>(`/lobby/${gameId}/join`, {
        method: 'POST'
    }),

    getFriends: () => apiCall<Friend[]>('/friends'),
    addFriend: (username: string) => apiCall<void>(`/friends/${username}`, {
        method: 'POST'
    }),

    searchUsers: (query: string, limit: number = 10) =>
        apiCall<UserProfile[]>(`/profile/search?query=${encodeURIComponent(query)}&limit=${limit}`),

    getAchievements: () => apiCall<Achievement[]>('/achievements'),

    getAnalytics: () => apiCall<Analytics>('/admin/analytics')
};