import {useCallback, useEffect, useRef, useState} from 'react';
import {useOverlay} from '../../context/OverlayContext';
import {Overlay} from './Overlay';
import {useOverlayBridge} from './OverlayBridge';
import {getKeycloak} from '../../keycloak';
import {friendsApi} from '../../services/friendsApi';
import './GameHost.css';

export interface GameHostProps {
  gameUrl: string;
  lobbyId: string;
  gameName: string;
  gameId: string;
  participantIds: string[];
  maxPlayers: number;
  onExit?: () => void;
  allowedOrigins?: string[];
}

export function GameHost({
  gameUrl,
  lobbyId,
  gameName,
  gameId: _gameId,
  participantIds,
  maxPlayers,
  onExit,
  allowedOrigins,
}: GameHostProps) {
  const iframeRef = useRef<HTMLIFrameElement>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  
  const { isOverlayVisible, toggleOverlay, closeOverlay } = useOverlay();

  const computedAllowedOrigins = allowedOrigins ?? (() => {
    try {
      const url = new URL(gameUrl);
      return [url.origin];
    } catch {
      return [];
    }
  })();

  const buildGameUrl = useCallback(() => {
    const keycloak = getKeycloak();
    const token = keycloak.token;
    const myId = keycloak.tokenParsed?.sub || keycloak.subject || null;

    if (!token) {
      console.error('No authentication token available');
      return null;
    }

    const baseUrl = gameUrl.endsWith('/') ? gameUrl : `${gameUrl}/`;
    const url = new URL(`game/${lobbyId}`, baseUrl);
    
    url.searchParams.set('token', token);
    url.searchParams.set('embedded', 'true');

    if (participantIds.length > 0) {
      url.searchParams.set('participants', participantIds.join(','));
    }
    if (myId) {
      url.searchParams.set('myId', myId);
    }
    if (maxPlayers) {
      url.searchParams.set('maxPlayers', String(maxPlayers));
    }

    return url.toString();
  }, [gameUrl, lobbyId, participantIds, maxPlayers]);

  const handleExit = useCallback(() => {
    closeOverlay();
    onExit?.();
  }, [closeOverlay, onExit]);

  const {
    isConnected: isGameConnected,
    gameInfo,
    notifyOverlayVisibility,
      notifyFriendRequestResult,
  } = useOverlayBridge({
    iframeRef,
    allowedOrigins: computedAllowedOrigins,
    onAchievementUnlocked: (achievementId, name) => {
      console.log(`[GameHost] Achievement unlocked: ${name} (${achievementId})`);
      // TODO: Show achievement notification via overlay
    },
    onChatMessageSend: (message, recipientId) => {
      console.log(`[GameHost] Chat message: ${message} to ${recipientId ?? 'all'}`);
      // TODO: Send via chat service
    },
    onGameStateChanged: (state) => {
      console.log(`[GameHost] Game state changed: ${state}`);
    },
    onGameEnded: (winnerId, isDraw) => {
      console.log(`[GameHost] Game ended. Winner: ${winnerId}, Draw: ${isDraw}`);
      // TODO: Handle game end, possibly return to lobby
    },
    onExitGame: () => {
      console.log(`[GameHost] Game requested exit`);
      handleExit();
    },
      onFriendRequestSend: async (username) => {
          console.log(`[GameHost] Friend request send to: ${username}`);
          try {
              await friendsApi.sendFriendRequestByUsername(username);
              notifyFriendRequestResult(true, username);
          } catch (error) {
              const errorMessage = error instanceof Error ? error.message : 'Failed to send friend request';
              notifyFriendRequestResult(false, username, errorMessage);
          }
      },
  });

  useEffect(() => {
    notifyOverlayVisibility(isOverlayVisible);
  }, [isOverlayVisible, notifyOverlayVisibility]);

  const handleIframeLoad = useCallback(() => {
    setIsLoading(false);
    setLoadError(null);
    console.log(`[GameHost] Game iframe loaded: ${gameName}`);
  }, [gameName]);

  const handleIframeError = useCallback(() => {
    setIsLoading(false);
    setLoadError('Failed to load game. Please try again.');
    console.error(`[GameHost] Failed to load game: ${gameName}`);
  }, [gameName]);

  const fullGameUrl = buildGameUrl();

  if (!fullGameUrl) {
    return (
      <div className="game-host game-host--error">
        <div className="game-host__error-content">
          <h2>Authentication Error</h2>
          <p>Unable to authenticate with the game server.</p>
          <button onClick={handleExit} className="btn-primary">
            Return to Platform
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="game-host">
      <Overlay />

      {!isOverlayVisible && (
        <div className="game-host__status-bar">
          <div className="game-host__status-bar-left">
            <span className="game-host__game-name">{gameInfo?.gameName ?? gameName}</span>
            {isGameConnected && (
              <span className="game-host__connection-status game-host__connection-status--connected">
                ● Connected
              </span>
            )}
          </div>
          <div className="game-host__status-bar-right">
            <button
              className="game-host__overlay-hint"
              onClick={toggleOverlay}
              title="Open Overlay (Shift+Tab)"
            >
              ⌨️ Shift+Tab for Overlay
            </button>
            <button
              className="game-host__exit-btn"
              onClick={handleExit}
              title="Exit Game"
            >
              ✕ Exit
            </button>
          </div>
        </div>
      )}

      {isLoading && (
        <div className="game-host__loading">
          <div className="game-host__loading-spinner" />
          <p>Loading {gameName}...</p>
        </div>
      )}

      {loadError && (
        <div className="game-host__error">
          <p>{loadError}</p>
          <button onClick={handleExit} className="btn-primary">
            Return to Platform
          </button>
        </div>
      )}

      <iframe
        ref={iframeRef}
        src={fullGameUrl}
        className="game-host__iframe"
        title={gameName}
        onLoad={handleIframeLoad}
        onError={handleIframeError}
        allow="fullscreen; autoplay"
      />
    </div>
  );
}

export default GameHost;
