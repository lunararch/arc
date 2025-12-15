import {apiCall} from './api';
import type {
    BalanceResponse,
    CreditTransaction,
    ProfileCustomization,
    PurchaseResponse,
    StoreItem,
    StoreItemCategory,
    StorePurchase,
    Wallet,
} from '../types/achievementStore';

export const achievementStoreApi = {

    getAllItems: () => {
        return apiCall<StoreItem[]>('/achievement-store/items');
    },

    getItemsByCategory: (category: StoreItemCategory) => {
        return apiCall<StoreItem[]>(`/achievement-store/items/category/${category}`);
    },

    getItem: (itemId: string) => {
        return apiCall<StoreItem>(`/achievement-store/items/${itemId}`);
    },

    getCategories: () => {
        return apiCall<string[]>('/achievement-store/categories');
    },

    getWallet: () => {
        return apiCall<Wallet>('/achievement-store/wallet');
    },

    getBalance: () => {
        return apiCall<BalanceResponse>('/achievement-store/wallet/balance');
    },

    purchaseItem: (itemId: string) => {
        return apiCall<PurchaseResponse>('/achievement-store/purchase', {
            method: 'POST',
            body: JSON.stringify({itemId}),
        });
    },

    getPurchaseHistory: () => {
        return apiCall<StorePurchase[]>('/achievement-store/purchases');
    },

    getOwnedItems: () => {
        return apiCall<StoreItem[]>('/achievement-store/owned');
    },

    getCustomization: () => {
        return apiCall<ProfileCustomization>('/achievement-store/customization');
    },

    getProfileCustomization: (profileId: string) => {
        return apiCall<ProfileCustomization>(`/achievement-store/customization/${profileId}`);
    },

    equipItem: (itemId: string) => {
        return apiCall<ProfileCustomization>('/achievement-store/equip', {
            method: 'POST',
            body: JSON.stringify({itemId}),
        });
    },

    unequipItem: (category: StoreItemCategory) => {
        return apiCall<ProfileCustomization>('/achievement-store/unequip', {
            method: 'POST',
            body: JSON.stringify({category}),
        });
    },

    getTransactions: (limit: number = 50) => {
        return apiCall<CreditTransaction[]>(`/achievement-store/transactions?limit=${limit}`);
    },

    grantCredits: (amount: number, reason: string = 'Admin testing grant') => {
        return apiCall<Wallet>(`/achievement-store/admin/grant-credits?amount=${amount}&reason=${encodeURIComponent(reason)}`, {
            method: 'POST',
        });
    },
};
