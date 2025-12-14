export interface ShopGame {
    gameId: string;
    name: string;
    description: string;
    iconUrl?: string;
    price: number;
    currency: string;
    isOnline: boolean;
    isOwned: boolean;
}

export interface LibraryGame {
    gameId: string;
    name: string;
    description: string;
    iconUrl?: string;
    gameUrl: string;
    isOnline: boolean;
    purchasedAt?: string;
}

export interface CheckoutResponse {
    checkoutUrl: string;
    sessionId?: string;
}

export interface OwnershipCheck {
    gameId: string;
    owned: boolean;
}

export interface Purchase {
    purchaseId: string;
    gameId: string;
    gameName: string;
    amount: number;
    currency: string;
    status: 'PENDING' | 'COMPLETED' | 'FAILED' | 'REFUNDED';
    createdAt: string;
    completedAt?: string;
}

export interface VerifySessionResponse {
    success: boolean;
    sessionId: string;
}
