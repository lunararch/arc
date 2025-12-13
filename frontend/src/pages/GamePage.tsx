import {useEffect, useState} from 'react';
import {Alert, Box, Button, CircularProgress, Typography} from '@mui/material';
import {ArrowBack} from '@mui/icons-material';
import {GameHost} from '../components/overlay';
import {OverlayProvider} from '../context/OverlayContext';
import {api} from '../services/api';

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

    const handleExit = () => {
    onBack();
    };

  if (loading) {
    return (
        <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            height: '100vh',
            gap: 2
        }}>
            <CircularProgress size={60}/>
            <Typography>Loading game...</Typography>
        </Box>
    );
  }

  if (error || !gameInfo) {
    return (
        <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            height: '100vh',
            gap: 2,
            p: 3
        }}>
            <Alert severity="error" sx={{mb: 2}}>
                <Typography variant="h6">Error</Typography>
                <Typography>{error || 'Unable to load game'}</Typography>
            </Alert>
            <Button
                onClick={onBack}
                variant="contained"
                startIcon={<ArrowBack/>}
            >
          Back to Lobby
            </Button>
        </Box>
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
