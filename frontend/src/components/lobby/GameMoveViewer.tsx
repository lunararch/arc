import MoveViewer from './MoveViewer';
import BlokusMoveViewer from './BlokusMoveViewer';

interface GameMoveViewerProps {
  gameId: string;
  fallbackId?: string;
  gameType?: string;
}

export default function GameMoveViewer({ gameId, fallbackId, gameType }: GameMoveViewerProps) {
  const resolvedGameType = gameType || inferGameType(gameId, fallbackId);

  switch (resolvedGameType) {
    case 'blokus':
      return <BlokusMoveViewer gameId={gameId} fallbackId={fallbackId} />;
    case 'tic-tac-toe':
    case 'tictactoe':
    default:
      return <MoveViewer gameId={gameId} fallbackId={fallbackId} />;
  }
}

function inferGameType(gameId?: string, fallbackId?: string): string {
  const id = gameId || fallbackId || '';
  
  if (id.toLowerCase().includes('blokus')) {
    return 'blokus';
  }
  if (id.toLowerCase().includes('tictactoe') || id.toLowerCase().includes('tic-tac-toe')) {
    return 'tic-tac-toe';
  }
  if (id.toLowerCase().includes('go-')) {
    return 'go';
  }
  if (id.toLowerCase().includes('rolit')) {
    return 'rolit';
  }
  
  return 'tic-tac-toe';
}
