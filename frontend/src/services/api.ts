import { getKeycloak } from '../keycloak';

const PLATFORM_API_URL = 'http://localhost:8081/api';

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
                    kc.login({ redirectUri: window.location.origin });
                } else {
                    console.error('Keycloak.login not available when handling 401');
                }
            } catch (e) {
                console.error('Error invoking keycloak.login after 401', e);
            }
            throw new Error('Authentication required');
        }
        throw new Error(`API call failed: ${response.statusText}`);
    }

    return response.json();
}

// Define types for API responses
interface UserProfile {
    id: string;
    username: string;
    email: string;
    firstName?: string;
    lastName?: string;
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

export const api = {
    getProfile: () => apiCall<UserProfile>('/profile'),
    updateProfile: (data: Partial<UserProfile>) => apiCall<UserProfile>('/profile', {
        method: 'PUT',
        body: JSON.stringify(data)
    }),

    getAvailableGames: () => apiCall<Game[]>('/games/available'),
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

    getAchievements: () => apiCall<Achievement[]>('/achievements'),

    getAnalytics: () => apiCall<Analytics>('/admin/analytics')
};