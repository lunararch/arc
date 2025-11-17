import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useState } from 'react';
import CreateLobbyModal from '../components/lobby/CreateLobbyModal';
import LobbyCard from '../components/lobby/LobbyCard';
import LobbyDetail from '../components/lobby/LobbyDetail';
import { useLobbies } from '../hooks';
import { useCreateLobby, useJoinLobby } from '../hooks';
import { useCurrentUserId } from '../hooks';
import type { CreateLobbyRequest } from '../types/lobby';
import '../styles/lobby.css';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 1000,
      refetchInterval: 5000,
    },
  },
});

interface LobbyPageContentProps {
  gameId: string;
  onBack?: () => void;
}

function LobbyPageContent({ gameId, onBack }: LobbyPageContentProps) {
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [selectedLobbyId, setSelectedLobbyId] = useState<string | null>(null);
  const currentUserId = useCurrentUserId();

  const { data: lobbies = [], isLoading, error } = useLobbies(gameId);

  const createMutation = useCreateLobby(gameId, (lobbyId) => {
    setShowCreateModal(false);
    setSelectedLobbyId(lobbyId);
  });

  const joinMutation = useJoinLobby(gameId, (lobbyId) => {
    setSelectedLobbyId(lobbyId);
  });

  const handleCreateLobby = (request: CreateLobbyRequest) => {
    createMutation.mutate(request);
  };

  const handleJoinLobby = (lobbyId: string) => {
    joinMutation.mutate(lobbyId);
  };

  const handleViewLobby = (lobbyId: string) => {
    setSelectedLobbyId(lobbyId);
  };

  const handleBack = () => {
    setSelectedLobbyId(null);
  };

  if (selectedLobbyId) {
    return (
      <LobbyDetail
        lobbyId={selectedLobbyId}
        currentUserId={currentUserId}
        onBack={handleBack}
      />
    );
  }

  return (
    <div className="lobby-page">
      <div className="lobby-page-header">
        <div className="lobby-page-header__title">
          {onBack && (
            <button onClick={onBack} className="btn-back">
              ← Back to Games
            </button>
          )}
          <h2>Game Lobbies</h2>
        </div>
        <button onClick={() => setShowCreateModal(true)} className="btn-primary">
          + Create Lobby
        </button>
      </div>

      {isLoading && <div className="loading">Loading lobbies...</div>}
      {error && <div className="error">Error loading lobbies: {error.message}</div>}

      {!isLoading && !error && lobbies.length === 0 && (
        <div className="lobby-page__empty">
          <p className="text-lg text-muted">🎮 No active lobbies</p>
          <p className="text-sm text-secondary">Create a lobby to start playing!</p>
        </div>
      )}

      {!isLoading && !error && lobbies.length > 0 && (
        <div className="lobbies-grid">
          {lobbies.map((lobby) => (
            <LobbyCard
              key={lobby.lobbyId}
              lobby={lobby}
              currentUserId={currentUserId}
              onJoin={handleJoinLobby}
              onView={handleViewLobby}
            />
          ))}
        </div>
      )}

      {showCreateModal && (
        <CreateLobbyModal
          gameId={gameId}
          gameName="Tic-Tac-Toe"
          onSubmit={handleCreateLobby}
          onClose={() => setShowCreateModal(false)}
        />
      )}

      {createMutation.isPending && <div className="loading-overlay">Creating lobby...</div>}
      {joinMutation.isPending && <div className="loading-overlay">Joining lobby...</div>}
    </div>
  );
}

export default function LobbyPage({ gameId, onBack }: { gameId: string; onBack?: () => void }) {
  return (
    <QueryClientProvider client={queryClient}>
      <LobbyPageContent gameId={gameId} onBack={onBack} />
    </QueryClientProvider>
  );
}
