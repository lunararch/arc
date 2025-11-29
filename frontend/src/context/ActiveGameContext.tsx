import { createContext, useContext, useState, useCallback, type ReactNode } from 'react';

export interface ActiveGame {
  lobbyId: string;
  gameId: string;
  gameName: string;
  gameUrl: string;
  participantIds: string[];
  maxPlayers: number;
}

interface ActiveGameContextType {
  activeGame: ActiveGame | null;
  isGameActive: boolean;
  startGame: (game: ActiveGame) => void;
  exitGame: () => void;
}

const ActiveGameContext = createContext<ActiveGameContextType | undefined>(undefined);

interface ActiveGameProviderProps {
  children: ReactNode;
}

export function ActiveGameProvider({ children }: ActiveGameProviderProps) {
  const [activeGame, setActiveGame] = useState<ActiveGame | null>(null);

  const startGame = useCallback((game: ActiveGame) => {
    console.log('[ActiveGameContext] Starting game:', game.gameName);
    setActiveGame(game);
  }, []);

  const exitGame = useCallback(() => {
    console.log('[ActiveGameContext] Exiting game');
    setActiveGame(null);
  }, []);

  return (
    <ActiveGameContext.Provider
      value={{
        activeGame,
        isGameActive: activeGame !== null,
        startGame,
        exitGame,
      }}
    >
      {children}
    </ActiveGameContext.Provider>
  );
}

export function useActiveGame(): ActiveGameContextType {
  const context = useContext(ActiveGameContext);
  if (!context) {
    throw new Error('useActiveGame must be used within ActiveGameProvider');
  }
  return context;
}
