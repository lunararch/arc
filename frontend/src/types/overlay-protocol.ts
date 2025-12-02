export interface OverlayMessage<T extends string = string, P = unknown> {
    readonly type: T;
    readonly payload: P;
    readonly timestamp: number;
    readonly correlationId?: string;
}

export type GameToArcMessageType =
    | 'OVERLAY_READY'
    | 'OVERLAY_OPEN'
    | 'OVERLAY_CLOSE'
    | 'ACHIEVEMENT_UNLOCKED'
    | 'GAME_STATE_CHANGED'
    | 'CHAT_MESSAGE_SEND'
    | 'PLAYER_STATUS_UPDATE'
    | 'GAME_ENDED'
    | 'EXIT_GAME'
    | 'FRIEND_REQUEST_SEND';

export interface OverlayReadyPayload {
    readonly gameId: string;
    readonly gameName: string;
    readonly version?: string;
}

export interface OverlayOpenPayload {
    readonly reason?: string;
}

export interface OverlayClosePayload {
    readonly reason?: string;
}

export interface AchievementUnlockedPayload {
    readonly achievementId: string;
    readonly achievementName: string;
    readonly description?: string;
    readonly points?: number;
}

export interface GameStateChangedPayload {
    readonly state: 'playing' | 'paused' | 'waiting' | 'ended';
    readonly currentPlayer?: string;
    readonly turnNumber?: number;
    readonly metadata?: Record<string, unknown>;
}

export interface ChatMessageSendPayload {
    readonly message: string;
    readonly recipientId?: string;
}

export interface PlayerStatusUpdatePayload {
    readonly playerId: string;
    readonly status: 'active' | 'idle' | 'disconnected';
}

export interface GameEndedPayload {
    readonly winnerId?: string;
    readonly loserId?: string;
    readonly isDraw: boolean;
    readonly finalScores?: Record<string, number>;
}

export interface ExitGamePayload {
    readonly reason?: string;
}

export interface FriendRequestSendPayload {
    readonly username: string;
}

export type GameToArcMessage =
    | OverlayMessage<'OVERLAY_READY', OverlayReadyPayload>
    | OverlayMessage<'OVERLAY_OPEN', OverlayOpenPayload>
    | OverlayMessage<'OVERLAY_CLOSE', OverlayClosePayload>
    | OverlayMessage<'ACHIEVEMENT_UNLOCKED', AchievementUnlockedPayload>
    | OverlayMessage<'GAME_STATE_CHANGED', GameStateChangedPayload>
    | OverlayMessage<'CHAT_MESSAGE_SEND', ChatMessageSendPayload>
    | OverlayMessage<'PLAYER_STATUS_UPDATE', PlayerStatusUpdatePayload>
    | OverlayMessage<'GAME_ENDED', GameEndedPayload>
    | OverlayMessage<'EXIT_GAME', ExitGamePayload>
    | OverlayMessage<'FRIEND_REQUEST_SEND', FriendRequestSendPayload>;

export type ArcToGameMessageType =
    | 'OVERLAY_INITIALIZED'
    | 'OVERLAY_VISIBILITY_CHANGED'
    | 'CHAT_MESSAGE_RECEIVED'
    | 'FRIEND_INVITE_RECEIVED'
    | 'FRIEND_REQUEST_RESULT'
    | 'ACHIEVEMENT_NOTIFICATION'
    | 'PLATFORM_COMMAND';

export interface OverlayInitializedPayload {
    readonly success: boolean;
    readonly userId: string;
    readonly username: string;
    readonly features: {
        readonly chat: boolean;
        readonly friends: boolean;
        readonly achievements: boolean;
        readonly gameInfo: boolean;
    };
}

export interface OverlayVisibilityChangedPayload {
    readonly isVisible: boolean;
}

export interface ChatMessageReceivedPayload {
    readonly messageId: string;
    readonly senderId: string;
    readonly senderName: string;
    readonly message: string;
    readonly timestamp: number;
}

export interface FriendInviteReceivedPayload {
    readonly inviteId: string;
    readonly fromUserId: string;
    readonly fromUserName: string;
    readonly gameId: string;
}

export interface FriendRequestResultPayload {
    readonly success: boolean;
    readonly username: string;
    readonly error?: string;
}

export interface AchievementNotificationPayload {
    readonly achievementId: string;
    readonly achievementName: string;
    readonly description: string;
    readonly iconUrl?: string;
    readonly points: number;
}

export interface PlatformCommandPayload {
    readonly command: 'pause' | 'resume' | 'exit' | 'screenshot';
    readonly reason?: string;
}

export type ArcToGameMessage =
    | OverlayMessage<'OVERLAY_INITIALIZED', OverlayInitializedPayload>
    | OverlayMessage<'OVERLAY_VISIBILITY_CHANGED', OverlayVisibilityChangedPayload>
    | OverlayMessage<'CHAT_MESSAGE_RECEIVED', ChatMessageReceivedPayload>
    | OverlayMessage<'FRIEND_INVITE_RECEIVED', FriendInviteReceivedPayload>
    | OverlayMessage<'FRIEND_REQUEST_RESULT', FriendRequestResultPayload>
    | OverlayMessage<'ACHIEVEMENT_NOTIFICATION', AchievementNotificationPayload>
    | OverlayMessage<'PLATFORM_COMMAND', PlatformCommandPayload>;

export function isGameToArcMessage(msg: unknown): msg is GameToArcMessage {
    if (typeof msg !== 'object' || msg === null) return false;
    const m = msg as Record<string, unknown>;

    const validTypes: GameToArcMessageType[] = [
        'OVERLAY_READY',
        'OVERLAY_OPEN',
        'OVERLAY_CLOSE',
        'ACHIEVEMENT_UNLOCKED',
        'GAME_STATE_CHANGED',
        'CHAT_MESSAGE_SEND',
        'PLAYER_STATUS_UPDATE',
        'GAME_ENDED',
        'EXIT_GAME',
        'FRIEND_REQUEST_SEND',
    ];

    return (
        typeof m.type === 'string' &&
        validTypes.includes(m.type as GameToArcMessageType) &&
        typeof m.timestamp === 'number'
    );
}

export function isArcToGameMessage(msg: unknown): msg is ArcToGameMessage {
    if (typeof msg !== 'object' || msg === null) return false;
    const m = msg as Record<string, unknown>;

    const validTypes: ArcToGameMessageType[] = [
        'OVERLAY_INITIALIZED',
        'OVERLAY_VISIBILITY_CHANGED',
        'CHAT_MESSAGE_RECEIVED',
        'FRIEND_INVITE_RECEIVED',
        'FRIEND_REQUEST_RESULT',
        'ACHIEVEMENT_NOTIFICATION',
        'PLATFORM_COMMAND',
    ];

    return (
        typeof m.type === 'string' &&
        validTypes.includes(m.type as ArcToGameMessageType) &&
        typeof m.timestamp === 'number'
    );
}

export function createOverlayMessage<T extends string, P>(
    type: T,
    payload: P,
    correlationId?: string
): OverlayMessage<T, P> {
    return {
        type,
        payload,
        timestamp: Date.now(),
        correlationId,
    };
}


export const OVERLAY_PROTOCOL = {
    MESSAGE_SOURCE: 'arc-overlay',
    TOGGLE_KEY: 'Tab',
    TOGGLE_MODIFIER: 'shift' as const,
} as const;
