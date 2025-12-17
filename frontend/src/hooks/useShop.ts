import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {shopApi} from '../services/shopApi';
import type {LibraryGame, Purchase, ShopGame} from '../types/shop';
import {getKeycloak} from '../keycloak';

const STRIPE_AUTH_STORAGE_KEY = 'stripe_redirect_auth';

export const shopQueryKeys = {
    all: ['shop'] as const,
    games: () => [...shopQueryKeys.all, 'games'] as const,
    library: () => [...shopQueryKeys.all, 'library'] as const,
    ownership: (gameId: string) => [...shopQueryKeys.all, 'ownership', gameId] as const,
    purchases: () => [...shopQueryKeys.all, 'purchases'] as const,
};

export function useShopGames() {
    return useQuery<ShopGame[]>({
        queryKey: shopQueryKeys.games(),
        queryFn: shopApi.getShopGames,
        staleTime: 1000 * 60,
    });
}

export function useLibrary() {
    return useQuery<LibraryGame[]>({
        queryKey: shopQueryKeys.library(),
        queryFn: shopApi.getLibrary,
        staleTime: 1000 * 60,
    });
}

export function useOwnership(gameId: string) {
    return useQuery({
        queryKey: shopQueryKeys.ownership(gameId),
        queryFn: () => shopApi.checkOwnership(gameId),
        enabled: !!gameId,
        staleTime: 1000 * 60 * 5,
    });
}

export function usePurchaseHistory() {
    return useQuery<Purchase[]>({
        queryKey: shopQueryKeys.purchases(),
        queryFn: shopApi.getPurchaseHistory,
        staleTime: 1000 * 60,
    });
}

export function useCreateCheckout() {
    return useMutation({
        mutationFn: (gameId: string) => shopApi.createCheckout(gameId),
        onSuccess: (data) => {
            if (data.checkoutUrl) {
                const keycloak = getKeycloak();
                if (keycloak.token && keycloak.refreshToken) {
                    const authState = {
                        token: keycloak.token,
                        refreshToken: keycloak.refreshToken,
                        idToken: keycloak.idToken,
                        timestamp: Date.now()
                    };
                    sessionStorage.setItem(STRIPE_AUTH_STORAGE_KEY, JSON.stringify(authState));
                    console.log('[useCreateCheckout] Saved auth state before Stripe redirect');
                }
                window.location.href = data.checkoutUrl;
            }
        },
        onError: (error) => {
            console.error('Checkout failed:', error);
        },
    });
}

export function useVerifySession() {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (sessionId: string) => shopApi.verifySession(sessionId),
        onSuccess: (data) => {
            if (data.success) {
                queryClient.invalidateQueries({queryKey: shopQueryKeys.library()});
                queryClient.invalidateQueries({queryKey: shopQueryKeys.games()});
                queryClient.invalidateQueries({queryKey: shopQueryKeys.purchases()});
            }
        },
    });
}
