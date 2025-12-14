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
        console.log('[shopApi] Fetching library...');
        const result = await apiCall<LibraryGame[]>('/shop/library');
        console.log('[shopApi] Library response:', result);
        return result;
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
