export type StoreItemCategory =
    | 'THEME'
    | 'PROFILE_BACKGROUND'
    | 'PROFILE_BORDER'
    | 'AVATAR_FRAME'
    | 'BADGE'
    | 'TITLE';

export interface StoreItem {
    id: string;
    name: string;
    description: string;
    category: StoreItemCategory;
    price: number;
    assetUrl: string | null;
    previewUrl: string | null;
    cssValue: string | null;
    owned: boolean;
    equipped: boolean;
    createdAt: string;
}

export interface Wallet {
    id: string;
    profileId: string;
    balance: number;
    totalEarned: number;
    totalSpent: number;
    createdAt: string;
    updatedAt: string;
}

export interface BalanceResponse {
    balance: number;
}

export interface StorePurchase {
    id: string;
    profileId: string;
    itemId: string;
    itemName: string;
    itemCategory: StoreItemCategory;
    pricePaid: number;
    purchasedAt: string;
}

export type CreditTransactionType =
    | 'ACHIEVEMENT_REWARD'
    | 'STORE_PURCHASE'
    | 'REFUND'
    | 'ADMIN_GRANT'
    | 'ADMIN_DEDUCT'
    | 'BONUS';

export interface CreditTransaction {
    id: string;
    profileId: string;
    type: CreditTransactionType;
    amount: number;
    balanceAfter: number;
    description: string;
    referenceId: string | null;
    createdAt: string;
}

export interface ProfileCustomization {
    profileId: string;
    activeTheme: string | null;
    activeProfileBackground: string | null;
    activeProfileBorder: string | null;
    activeAvatarFrame: string | null;
    activeBadge: string | null;
    activeTitle: string | null;
    themeItem: StoreItem | null;
    backgroundItem: StoreItem | null;
    borderItem: StoreItem | null;
    frameItem: StoreItem | null;
    badgeItem: StoreItem | null;
    titleItem: StoreItem | null;
}

export interface PurchaseResponse {
    success: boolean;
    purchaseId?: string;
    itemName?: string;
    pricePaid?: number;
    newBalance?: number;
    error?: string;
    message?: string;
    balance?: number;
    required?: number;
}

export interface CategoryInfo {
    id: StoreItemCategory;
    label: string;
    description: string;
    icon: string;
}

export const STORE_CATEGORIES: CategoryInfo[] = [
    {id: 'THEME', label: 'Themes', description: 'Platform color themes', icon: '🎨'},
    {id: 'PROFILE_BACKGROUND', label: 'Backgrounds', description: 'Profile page backgrounds', icon: '🖼️'},
    {id: 'PROFILE_BORDER', label: 'Borders', description: 'Avatar border styles', icon: '⭕'},
    {id: 'AVATAR_FRAME', label: 'Frames', description: 'Decorative avatar frames', icon: '🖼️'},
    {id: 'BADGE', label: 'Badges', description: 'Profile badges', icon: '🏅'},
    {id: 'TITLE', label: 'Titles', description: 'Display titles', icon: '👑'},
];

export function getCategoryLabel(category: StoreItemCategory): string {
    const info = STORE_CATEGORIES.find(c => c.id === category);
    return info?.label ?? category;
}

export function getCategoryIcon(category: StoreItemCategory): string {
    const info = STORE_CATEGORIES.find(c => c.id === category);
    return info?.icon ?? '🛒';
}
