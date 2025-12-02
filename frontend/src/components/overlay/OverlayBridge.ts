import {
    type ArcToGameMessage,
    createOverlayMessage,
    type GameToArcMessage,
    isGameToArcMessage,
    OVERLAY_PROTOCOL
} from '../../types/overlay-protocol';
import {useCallback, useEffect, useRef, useState} from 'react';

export interface OverlayBridgeConfig {
  gameIframe: HTMLIFrameElement | null;
  allowedOrigins: string[];
  onGameMessage: (message: GameToArcMessage) => void;
  onGameReady?: (gameId: string, gameName: string) => void;
  onOverlayToggle?: (visible: boolean) => void;
}

export interface GameConnection {
  gameId: string;
  gameName: string;
  origin: string;
  isReady: boolean;
  connectedAt: number;
}

export class OverlayBridge {
  private config: OverlayBridgeConfig;
  private connection: GameConnection | null = null;
  private messageHandler: ((event: MessageEvent) => void) | null = null;
  private pendingMessages: ArcToGameMessage[] = [];

  constructor(config: OverlayBridgeConfig) {
    this.config = config;
  }

  connect(): void {
    if (this.messageHandler) {
      this.disconnect();
    }

    this.messageHandler = (event: MessageEvent) => {
      this.handleMessage(event);
    };

    window.addEventListener('message', this.messageHandler);
    console.log('[OverlayBridge] Connected and listening for game messages');
  }

  disconnect(): void {
    if (this.messageHandler) {
      window.removeEventListener('message', this.messageHandler);
      this.messageHandler = null;
    }
    this.connection = null;
    this.pendingMessages = [];
    console.log('[OverlayBridge] Disconnected');
  }

  updateIframe(iframe: HTMLIFrameElement | null): void {
    this.config.gameIframe = iframe;
    this.connection = null;
    this.pendingMessages = [];
  }

  sendToGame(message: ArcToGameMessage): boolean {
    const iframe = this.config.gameIframe;
    
    if (!iframe?.contentWindow) {
      console.warn('[OverlayBridge] No iframe available, queuing message');
      this.pendingMessages.push(message);
      return false;
    }

    if (!this.connection?.isReady) {
      console.warn('[OverlayBridge] Game not ready, queuing message');
      this.pendingMessages.push(message);
      return false;
    }

    try {
      iframe.contentWindow.postMessage(
        { source: OVERLAY_PROTOCOL.MESSAGE_SOURCE, ...message },
        this.connection.origin
      );
      return true;
    } catch (error) {
      console.error('[OverlayBridge] Failed to send message:', error);
      return false;
    }
  }

  notifyOverlayVisibility(isVisible: boolean): void {
    this.sendToGame(
      createOverlayMessage('OVERLAY_VISIBILITY_CHANGED', { isVisible })
    );
  }

  notifyAchievement(
    achievementId: string,
    achievementName: string,
    description: string,
    points: number,
    iconUrl?: string
  ): void {
    this.sendToGame(
      createOverlayMessage('ACHIEVEMENT_NOTIFICATION', {
        achievementId,
        achievementName,
        description,
        points,
        iconUrl,
      })
    );
  }

  notifyChatMessage(
    messageId: string,
    senderId: string,
    senderName: string,
    message: string
  ): void {
    this.sendToGame(
      createOverlayMessage('CHAT_MESSAGE_RECEIVED', {
        messageId,
        senderId,
        senderName,
        message,
        timestamp: Date.now(),
      })
    );
  }

    notifyFriendRequestResult(success: boolean, username: string, error?: string): void {
        this.sendToGame(
            createOverlayMessage('FRIEND_REQUEST_RESULT', {
                success,
                username,
                error,
            })
        );
    }

  getConnection(): GameConnection | null {
    return this.connection;
  }

  isConnected(): boolean {
    return this.connection?.isReady ?? false;
  }

  private handleMessage(event: MessageEvent): void {
    if (!this.isAllowedOrigin(event.origin)) {
      return;
    }

    const data = event.data;
    if (typeof data !== 'object' || data === null) return;
    if (data.source !== OVERLAY_PROTOCOL.MESSAGE_SOURCE) return;

    if (!isGameToArcMessage(data)) {
      console.warn('[OverlayBridge] Invalid message format:', data);
      return;
    }

    console.log('[OverlayBridge] Received message:', data.type);

    switch (data.type) {
      case 'OVERLAY_READY':
        this.handleGameReady(data.payload, event.origin);
        break;
      case 'OVERLAY_OPEN':
        this.config.onOverlayToggle?.(true);
        break;
      case 'OVERLAY_CLOSE':
        this.config.onOverlayToggle?.(false);
        break;
      default:
        this.config.onGameMessage(data);
    }
  }

  private handleGameReady(
    payload: { gameId: string; gameName: string; version?: string },
    origin: string
  ): void {
    this.connection = {
      gameId: payload.gameId,
      gameName: payload.gameName,
      origin,
      isReady: true,
      connectedAt: Date.now(),
    };

    console.log(`[OverlayBridge] Game connected: ${payload.gameName} (${payload.gameId})`);

    this.sendToGame(
      createOverlayMessage('OVERLAY_INITIALIZED', {
        success: true,
        userId: '',
        username: '',
        features: {
          chat: true,
          friends: true,
          achievements: true,
          gameInfo: true,
        },
      })
    );

    const pending = [...this.pendingMessages];
    this.pendingMessages = [];
    pending.forEach((msg) => this.sendToGame(msg));

    this.config.onGameReady?.(payload.gameId, payload.gameName);
  }

  //TODO hardcoded localhost/ip
  private isAllowedOrigin(origin: string): boolean {
    if (origin.includes('localhost') || origin.includes('127.0.0.1')) {
      return true;
    }
    return this.config.allowedOrigins.some(
      (allowed) => origin === allowed || origin.endsWith(allowed)
    );
  }
}



export interface UseOverlayBridgeOptions {
  iframeRef: React.RefObject<HTMLIFrameElement | null>;
  allowedOrigins?: string[];
  userId?: string;
  username?: string;
  onAchievementUnlocked?: (achievementId: string, name: string) => void;
  onChatMessageSend?: (message: string, recipientId?: string) => void;
  onGameStateChanged?: (state: string) => void;
  onGameEnded?: (winnerId?: string, isDraw?: boolean) => void;
  onExitGame?: () => void;
    onFriendRequestSend?: (username: string) => void;
}

export interface UseOverlayBridgeResult {
  isConnected: boolean;
  gameInfo: { gameId: string; gameName: string } | null;
  notifyOverlayVisibility: (isVisible: boolean) => void;
  notifyAchievement: (id: string, name: string, desc: string, points: number) => void;
  notifyChatMessage: (messageId: string, senderId: string, senderName: string, message: string) => void;
    notifyFriendRequestResult: (success: boolean, username: string, error?: string) => void;
}

export function useOverlayBridge(
  options: UseOverlayBridgeOptions
): UseOverlayBridgeResult {
  const bridgeRef = useRef<OverlayBridge | null>(null);
  const [isConnected, setIsConnected] = useState(false);
  const [gameInfo, setGameInfo] = useState<{ gameId: string; gameName: string } | null>(null);
  
  const callbacksRef = useRef(options);
  callbacksRef.current = options;

  useEffect(() => {
    if (bridgeRef.current) {
      return;
    }

    const bridge = new OverlayBridge({
      gameIframe: null,
      allowedOrigins: callbacksRef.current.allowedOrigins ?? [],
      onGameMessage: (message: GameToArcMessage) => {
        switch (message.type) {
          case 'ACHIEVEMENT_UNLOCKED':
            callbacksRef.current.onAchievementUnlocked?.(
              message.payload.achievementId,
              message.payload.achievementName
            );
            break;
          case 'CHAT_MESSAGE_SEND':
            callbacksRef.current.onChatMessageSend?.(
              message.payload.message,
              message.payload.recipientId
            );
            break;
          case 'GAME_STATE_CHANGED':
            callbacksRef.current.onGameStateChanged?.(message.payload.state);
            break;
          case 'GAME_ENDED':
            callbacksRef.current.onGameEnded?.(
              message.payload.winnerId,
              message.payload.isDraw
            );
            break;
          case 'EXIT_GAME':
            callbacksRef.current.onExitGame?.();
            break;
            case 'FRIEND_REQUEST_SEND':
                callbacksRef.current.onFriendRequestSend?.(message.payload.username);
                break;
        }
      },
      onGameReady: (gameId: string, gameName: string) => {
        setIsConnected(true);
        setGameInfo({ gameId, gameName });
      },
    });

    bridgeRef.current = bridge;
    bridge.connect();

    return () => {
      bridge.disconnect();
      bridgeRef.current = null;
    };
  }, []);

  useEffect(() => {
    if (bridgeRef.current && options.iframeRef.current) {
      bridgeRef.current.updateIframe(options.iframeRef.current);
    }
  }, [options.iframeRef.current]);

  const notifyOverlayVisibility = useCallback((isVisible: boolean) => {
    bridgeRef.current?.notifyOverlayVisibility(isVisible);
  }, []);

  const notifyAchievement = useCallback(
    (id: string, name: string, desc: string, points: number) => {
      bridgeRef.current?.notifyAchievement(id, name, desc, points);
    },
    []
  );

  const notifyChatMessage = useCallback(
    (messageId: string, senderId: string, senderName: string, message: string) => {
      bridgeRef.current?.notifyChatMessage(messageId, senderId, senderName, message);
    },
    []
  );

    const notifyFriendRequestResult = useCallback(
        (success: boolean, username: string, error?: string) => {
            bridgeRef.current?.notifyFriendRequestResult(success, username, error);
        },
        []
    );

  return {
    isConnected,
    gameInfo,
    notifyOverlayVisibility,
    notifyAchievement,
    notifyChatMessage,
      notifyFriendRequestResult,
  };
}
