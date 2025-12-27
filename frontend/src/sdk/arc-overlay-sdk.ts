import {useEffect, useRef, useState} from 'react';


export interface OverlayMessage<T extends string = string, P = unknown> {
    readonly type: T;
    readonly payload: P;
    readonly timestamp: number;
    readonly source: string;
    readonly correlationId?: string;
}

export const OVERLAY_PROTOCOL = {
    MESSAGE_SOURCE: 'arc-overlay',
    TOGGLE_KEY: 'Tab',
    TOGGLE_MODIFIER: 'shift' as const,
} as const;

export interface ArcOverlaySDKConfig {
    gameId: string;
    gameName: string;
    version?: string;
    onOverlayVisibilityChange?: (visible: boolean) => void;
    onChatMessageReceived?: (senderId: string, senderName: string, message: string) => void;
    onPlatformCommand?: (command: 'pause' | 'resume' | 'exit' | 'screenshot') => void;
    onInitialized?: (userId: string, username: string) => void;
    onAchievementNotification?: (achievementId: string, name: string, description: string) => void;
    onFriendRequestResult?: (success: boolean, username: string, error?: string) => void;
}

export class ArcOverlaySDK {
    private config: ArcOverlaySDKConfig;
    private isEmbedded = false;
    private parentOrigin: string | null = null;
    private messageHandler: ((event: MessageEvent) => void) | null = null;

    constructor(config: ArcOverlaySDKConfig) {
        this.config = config;
        this.isEmbedded = this.checkIfEmbedded();
    }

    private checkIfEmbedded(): boolean {
        try {
            const urlParams = new URLSearchParams(window.location.search);
            if (urlParams.get('embedded') === 'true') {
                return true;
            }
            return window.self !== window.top;
        } catch {
            return true;
        }
    }

    connect(): void {
        if (!this.isEmbedded) {
            return;
        }

        if (this.messageHandler) {
            this.disconnect();
        }

        this.messageHandler = (event: MessageEvent) => {
            this.handleMessage(event);
        };

        window.addEventListener('message', this.messageHandler);

        this.sendToParent('OVERLAY_READY', {
            gameId: this.config.gameId,
            gameName: this.config.gameName,
            version: this.config.version,
        });
    }

    disconnect(): void {
        if (this.messageHandler) {
            window.removeEventListener('message', this.messageHandler);
            this.messageHandler = null;
        }
        this.parentOrigin = null;
    }

    openOverlay(reason?: string): void {
        this.sendToParent('OVERLAY_OPEN', {reason});
    }

    closeOverlay(reason?: string): void {
        this.sendToParent('OVERLAY_CLOSE', {reason});
    }

    unlockAchievement(
        achievementId: string,
        achievementName: string,
        description?: string,
        points?: number
    ): void {
        this.sendToParent('ACHIEVEMENT_UNLOCKED', {
            achievementId,
            achievementName,
            description,
            points,
        });
    }

    updateGameState(
        state: 'playing' | 'paused' | 'waiting' | 'ended',
        options?: {
            currentPlayer?: string;
            turnNumber?: number;
            metadata?: Record<string, unknown>;
        }
    ): void {
        this.sendToParent('GAME_STATE_CHANGED', {
            state,
            currentPlayer: options?.currentPlayer,
            turnNumber: options?.turnNumber,
            metadata: options?.metadata,
        });
    }

    sendChatMessage(message: string, recipientId?: string): void {
        this.sendToParent('CHAT_MESSAGE_SEND', {
            message,
            recipientId,
        });
    }

    endGame(
        options: {
            winnerId?: string;
            loserId?: string;
            isDraw?: boolean;
            finalScores?: Record<string, number>;
        } = {}
    ): void {
        this.sendToParent('GAME_ENDED', {
            winnerId: options.winnerId,
            loserId: options.loserId,
            isDraw: options.isDraw ?? false,
            finalScores: options.finalScores,
        });
    }

    exitGame(reason?: string): void {
        this.sendToParent('EXIT_GAME', {reason});
    }

    sendFriendRequest(username: string): void {
        this.sendToParent('FRIEND_REQUEST_SEND', {username});
    }

    private sendToParent(type: string, payload: unknown): void {
        if (!this.isEmbedded) {
            return;
        }

        const message: OverlayMessage = {
            type,
            payload,
            timestamp: Date.now(),
            source: OVERLAY_PROTOCOL.MESSAGE_SOURCE,
        };

        try {
            window.parent.postMessage(message, '*');
        } catch (error) {
            console.error('[ArcOverlaySDK] Failed to send message:', error);
        }
    }

    private handleMessage(event: MessageEvent): void {
        const data = event.data;

        if (typeof data !== 'object' || data === null) return;
        if (data.source !== OVERLAY_PROTOCOL.MESSAGE_SOURCE) return;

        if (!this.parentOrigin) {
            this.parentOrigin = event.origin;
        }

        switch (data.type) {
            case 'OVERLAY_INITIALIZED':
                this.handleInitialized(data.payload);
                break;
            case 'OVERLAY_VISIBILITY_CHANGED':
                this.config.onOverlayVisibilityChange?.(data.payload.isVisible);
                break;
            case 'CHAT_MESSAGE_RECEIVED':
                this.config.onChatMessageReceived?.(
                    data.payload.senderId,
                    data.payload.senderName,
                    data.payload.message
                );
                break;
            case 'PLATFORM_COMMAND':
                this.config.onPlatformCommand?.(data.payload.command);
                break;
            case 'ACHIEVEMENT_NOTIFICATION':
                this.config.onAchievementNotification?.(
                    data.payload.achievementId,
                    data.payload.achievementName,
                    data.payload.description
                );
                break;
            case 'FRIEND_REQUEST_RESULT':
                this.config.onFriendRequestResult?.(
                    data.payload.success,
                    data.payload.username,
                    data.payload.error
                );
                break;
        }
    }

    private handleInitialized(payload: {
        success: boolean;
        userId: string;
        username: string;
    }): void {
        if (payload.success) {
            this.config.onInitialized?.(payload.userId, payload.username);
        }
    }
}

export function detectEmbedded(): boolean {
    try {
        const urlParams = new URLSearchParams(window.location.search);
        if (urlParams.get('embedded') === 'true') {
            return true;
        }
        return window.self !== window.top;
    } catch {
        return true;
    }
}

export interface UseArcOverlayConfig {
    gameId: string;
    gameName: string;
    version?: string;
    onPlatformCommand?: (command: 'pause' | 'resume' | 'exit' | 'screenshot') => void;
}

export interface UseArcOverlayResult {
    isConnected: boolean;
    isEmbedded: boolean;
    isOverlayVisible: boolean;
    userInfo: { userId: string; username: string } | null;
    openOverlay: (reason?: string) => void;
    closeOverlay: (reason?: string) => void;
    unlockAchievement: (
        achievementId: string,
        achievementName: string,
        description?: string,
        points?: number
    ) => void;
    updateGameState: (
        state: 'playing' | 'paused' | 'waiting' | 'ended',
        options?: {
            currentPlayer?: string;
            turnNumber?: number;
            metadata?: Record<string, unknown>;
        }
    ) => void;
    sendChatMessage: (message: string, recipientId?: string) => void;
    sendFriendRequest: (username: string) => void;
    endGame: (options?: {
        winnerId?: string;
        loserId?: string;
        isDraw?: boolean;
        finalScores?: Record<string, number>;
    }) => void;
    exitGame: (reason?: string) => void;
}

export function useArcOverlay(config: UseArcOverlayConfig): UseArcOverlayResult {
    const sdkRef = useRef<ArcOverlaySDK | null>(null);
    const [isConnected, setIsConnected] = useState(false);
    const [isOverlayVisible, setIsOverlayVisible] = useState(false);
    const [userInfo, setUserInfo] = useState<{ userId: string; username: string } | null>(null);
    const isEmbedded = detectEmbedded();


    const configRef = useRef(config);
    configRef.current = config;

    useEffect(() => {
        const sdk = new ArcOverlaySDK({
            gameId: configRef.current.gameId,
            gameName: configRef.current.gameName,
            version: configRef.current.version,
            onOverlayVisibilityChange: setIsOverlayVisible,
            onInitialized: (userId, username) => {
                setIsConnected(true);
                setUserInfo({ userId, username });
            },
            onPlatformCommand: configRef.current.onPlatformCommand,
        });

        sdkRef.current = sdk;
        sdk.connect();

        return () => {
            sdk.disconnect();
            sdkRef.current = null;
        };
    }, []);

    const openOverlay = (reason?: string) => {
        sdkRef.current?.openOverlay(reason);
    };

    const closeOverlay = (reason?: string) => {
        sdkRef.current?.closeOverlay(reason);
    };

    const unlockAchievement = (achievementId: string, achievementName: string, description?: string, points?: number) => {
        sdkRef.current?.unlockAchievement(achievementId, achievementName, description, points);
    };

    const updateGameState = (
        state: 'playing' | 'paused' | 'waiting' | 'ended',
        options?: {
            currentPlayer?: string;
            turnNumber?: number;
            metadata?: Record<string, unknown>;
        }
    ) => {
        sdkRef.current?.updateGameState(state, options);
    };

    const sendChatMessage = (message: string, recipientId?: string) => {
        sdkRef.current?.sendChatMessage(message, recipientId);
    };

    const sendFriendRequest = (username: string) => {
        sdkRef.current?.sendFriendRequest(username);
    };

    const endGame = (options?: {
        winnerId?: string;
        loserId?: string;
        isDraw?: boolean;
        finalScores?: Record<string, number>;
    }) => {
        sdkRef.current?.endGame(options);
    };

    const exitGame = (reason?: string) => {
        sdkRef.current?.exitGame(reason);
    };

    return {
        isConnected,
        isEmbedded,
        isOverlayVisible,
        userInfo,
        openOverlay,
        closeOverlay,
        unlockAchievement,
        updateGameState,
        sendChatMessage,
        sendFriendRequest,
        endGame,
        exitGame,
    };
}

// let globalSdkInstance: ArcOverlaySDK | null = null;
//
// export function initArcOverlay(config: ArcOverlaySDKConfig): ArcOverlaySDK {
//     if (globalSdkInstance) {
//         globalSdkInstance.disconnect();
//     }
//     globalSdkInstance = new ArcOverlaySDK(config);
//     globalSdkInstance.connect();
//     return globalSdkInstance;
// }
//
// export function getArcOverlay(): ArcOverlaySDK | null {
//     return globalSdkInstance;
// }
