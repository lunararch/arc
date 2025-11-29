import { useEffect, useState, useCallback } from 'react';
import { GameHost } from '../components/overlay';
import { OverlayProvider } from '../context/OverlayContext';
import { api } from '../services/api';

interface GamePageProps {
  lobbyId: string;
  gameId: string;
  participantIds: string[];
  maxPlayers: number;
  onBack: () => void;
}

interface GameInfo {
  gameUrl: string;
  gameName: string;
}

export function GamePage({
  lobbyId,
  gameId,
  participantIds,
  maxPlayers,
  onBack,
}: GamePageProps) {
  const [gameInfo, setGameInfo] = useState<GameInfo | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchGameInfo = async () => {
      try {
        const game = await api.getGameById(gameId);
        setGameInfo({
          gameUrl: game.gameUrl,
          gameName: game.name,
        });
        setLoading(false);
      } catch (err) {
        console.error('Failed to fetch game info:', err);
        setError('Failed to load game information');
        setLoading(false);
      }
    };

    fetchGameInfo();
  }, [gameId]);

  const handleExit = useCallback(() => {
    onBack();
  }, [onBack]);

  if (loading) {
    return (
      <div className="game-page-loading">
        <div className="loading-spinner" />
        <p>Loading game...</p>
      </div>
    );
  }

  if (error || !gameInfo) {
    return (
      <div className="game-page-error">
        <h2>Error</h2>
        <p>{error || 'Unable to load game'}</p>
        <button onClick={onBack} className="btn-primary">
          Back to Lobby
        </button>
      </div>
    );
  }

  return (
    <OverlayProvider>
      <GameHost
        gameUrl={gameInfo.gameUrl}
        lobbyId={lobbyId}
        gameName={gameInfo.gameName}
        gameId={gameId}
        participantIds={participantIds}
        maxPlayers={maxPlayers}
        onExit={handleExit}
      />
    </OverlayProvider>
  );
}

export default GamePage;
