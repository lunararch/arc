import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {achievementStoreApi} from '../services/achievementStoreApi';
import type {StoreItemCategory} from '../types/achievementStore';

export const achievementStoreQueryKeys = {
    all: ['achievementStore'] as const,
    items: () => [...achievementStoreQueryKeys.all, 'items'] as const,
    itemsByCategory: (category: StoreItemCategory) => [...achievementStoreQueryKeys.items(), category] as const,
    item: (id: string) => [...achievementStoreQueryKeys.items(), id] as const,
    wallet: () => [...achievementStoreQueryKeys.all, 'wallet'] as const,
    balance: () => [...achievementStoreQueryKeys.wallet(), 'balance'] as const,
    purchases: () => [...achievementStoreQueryKeys.all, 'purchases'] as const,
    owned: () => [...achievementStoreQueryKeys.all, 'owned'] as const,
    customization: () => [...achievementStoreQueryKeys.all, 'customization'] as const,
    profileCustomization: (profileId: string) => [...achievementStoreQueryKeys.customization(), profileId] as const,
    transactions: (limit?: number) => [...achievementStoreQueryKeys.all, 'transactions', limit] as const,
    categories: () => [...achievementStoreQueryKeys.all, 'categories'] as const,
};

export const useStoreItems = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.items(),
        queryFn: achievementStoreApi.getAllItems,
        staleTime: 30000,
    });
};

export const useStoreItemsByCategory = (category: StoreItemCategory) => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.itemsByCategory(category),
        queryFn: () => achievementStoreApi.getItemsByCategory(category),
        staleTime: 30000,
    });
};

export const useStoreItem = (itemId: string) => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.item(itemId),
        queryFn: () => achievementStoreApi.getItem(itemId),
        enabled: !!itemId,
    });
};

export const useStoreCategories = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.categories(),
        queryFn: achievementStoreApi.getCategories,
        staleTime: Infinity,
    });
};

export const useWallet = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.wallet(),
        queryFn: achievementStoreApi.getWallet,
        staleTime: 10000,
    });
};

export const useBalance = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.balance(),
        queryFn: achievementStoreApi.getBalance,
        staleTime: 5000,
        select: (data) => data.balance,
    });
};

export const usePurchaseItem = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (itemId: string) => achievementStoreApi.purchaseItem(itemId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.items()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.wallet()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.owned()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.purchases()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.transactions()});
        },
    });
};

export const useStorePurchaseHistory = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.purchases(),
        queryFn: achievementStoreApi.getPurchaseHistory,
    });
};

export const useOwnedItems = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.owned(),
        queryFn: achievementStoreApi.getOwnedItems,
    });
};

export const useCustomization = () => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.customization(),
        queryFn: achievementStoreApi.getCustomization,
    });
};

export const useProfileCustomization = (profileId: string) => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.profileCustomization(profileId),
        queryFn: async () => {
            try {
                return await achievementStoreApi.getProfileCustomization(profileId);
            } catch (error) {
                console.error('[useProfileCustomization] Error:', error);
                throw error;
            }
        },
        enabled: !!profileId,
        staleTime: 1000 * 60 * 5,
        retry: 3,
        retryDelay: 1000,
    });
};

export const useEquipItem = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (itemId: string) => achievementStoreApi.equipItem(itemId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.customization()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.items()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.owned()});
        },
    });
};

export const useUnequipItem = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (category: StoreItemCategory) => achievementStoreApi.unequipItem(category),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.customization()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.items()});
            queryClient.invalidateQueries({queryKey: achievementStoreQueryKeys.owned()});
        },
    });
};

export const useTransactions = (limit: number = 50) => {
    return useQuery({
        queryKey: achievementStoreQueryKeys.transactions(limit),
        queryFn: () => achievementStoreApi.getTransactions(limit),
    });
};
