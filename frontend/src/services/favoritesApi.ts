import {apiCall} from './api';

export interface FavoriteGame {
    gameId: string;
    name: string;
    description: string;
    iconUrl?: string;
    gameUrl: string;
    isOnline: boolean;
    addedAt?: string;
}

export interface FavoriteGameIdsResponse {
    favoriteGameIds: string[];
}

export const favoritesApi = {

    getMyFavorites: () => {
        return apiCall<FavoriteGame[]>('/favorites');
    },

    getMyFavoriteIds: () => {
        return apiCall<FavoriteGameIdsResponse>('/favorites/ids');
    },

    getFavoritesByProfile: (profileId: string) => {
        return apiCall<FavoriteGame[]>(`/favorites/profile/${profileId}`);
    },

    addFavorite: (gameId: string) => {
        return apiCall<{ message: string }>('/favorites', {
            method: 'POST',
            body: JSON.stringify({gameId})
        });
    },

    removeFavorite: (gameId: string) => {
        return apiCall<{ message: string }>(`/favorites/${gameId}`, {
            method: 'DELETE'
        });
    },

    checkFavorite: (gameId: string) => {
        return apiCall<{ isFavorite: boolean }>(`/favorites/check/${gameId}`);
    }
};
