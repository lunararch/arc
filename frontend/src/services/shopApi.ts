import {apiCall} from './api';
import type {
    CheckoutResponse,
    LibraryGame,
    OwnershipCheck,
    Purchase,
    ShopGame,
    VerifySessionResponse
} from '../types/shop';

export const shopApi = {

    getShopGames: () => {
        return apiCall<ShopGame[]>('/shop/games');
    },

    getLibrary: async () => {
        return await apiCall<LibraryGame[]>('/shop/library');
    },

    checkOwnership: (gameId: string) => {
        return apiCall<OwnershipCheck>(`/shop/ownership/${gameId}`);
    },

    createCheckout: (gameId: string) => {
        return apiCall<CheckoutResponse>('/shop/checkout', {
            method: 'POST',
            body: JSON.stringify({gameId})
        });
    },

    verifySession: (sessionId: string) => {
        return apiCall<VerifySessionResponse>(`/shop/verify-session?sessionId=${encodeURIComponent(sessionId)}`);
    },

    getPurchaseHistory: () => {
        return apiCall<Purchase[]>('/shop/purchases');
    }
};
