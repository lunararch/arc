import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useState } from 'react';
import CreateLobbyModal from '../components/lobby/CreateLobbyModal';
import LobbyCard from '../components/lobby/LobbyCard';
import LobbyDetail from '../components/lobby/LobbyDetail';
import PlayerName from '../components/lobby/PlayerName';
import { useLobbies } from '../hooks';
import { useCreateLobby, useJoinLobby } from '../hooks';
import { useCurrentUserId } from '../hooks';
import type { CreateLobbyRequest } from '../types/lobby';
import { LobbyStatus } from '../types/lobby';
import '../styles/lobby.css';
import formatLobbyTitle from '../components/lobby/lobbyUtils';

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

type LobbyTab = 'available' | 'in-progress' | 'completed';

function LobbyPageContent({ gameId, onBack }: LobbyPageContentProps) {
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [selectedLobbyId, setSelectedLobbyId] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<LobbyTab>('available');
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

  const filteredLobbies = lobbies.filter((lobby) => {
    switch (activeTab) {
      case 'available':
        return lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL;
      case 'in-progress':
        return lobby.status === LobbyStatus.IN_PROGRESS;
      case 'completed':
        return lobby.status === LobbyStatus.COMPLETED;
      default:
        return true;
    }
  });

  if (selectedLobbyId) {
    return (
      <LobbyDetail
        lobbyId={selectedLobbyId}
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

      <div className="lobby-tabs">
        <button
          className={`lobby-tab ${activeTab === 'available' ? 'active' : ''}`}
          onClick={() => setActiveTab('available')}
        >
          Looking for Players ({lobbies.filter(l => l.status === LobbyStatus.WAITING || l.status === LobbyStatus.FULL).length})
        </button>
        <button
          className={`lobby-tab ${activeTab === 'in-progress' ? 'active' : ''}`}
          onClick={() => setActiveTab('in-progress')}
        >
          In Progress ({lobbies.filter(l => l.status === LobbyStatus.IN_PROGRESS).length})
        </button>
        <button
          className={`lobby-tab ${activeTab === 'completed' ? 'active' : ''}`}
          onClick={() => setActiveTab('completed')}
        >
          Completed ({lobbies.filter(l => l.status === LobbyStatus.COMPLETED).length})
        </button>
      </div>

      {isLoading && <div className="loading">Loading lobbies...</div>}
      {error && <div className="error">Error loading lobbies: {error.message}</div>}

      {!isLoading && !error && filteredLobbies.length === 0 && (
        <div className="lobby-page__empty">
          <p className="text-lg text-muted">
            {activeTab === 'available' && '🎮 No lobbies looking for players'}
            {activeTab === 'in-progress' && '⏳ No games in progress'}
            {activeTab === 'completed' && '✅ No completed games'}
          </p>
          <p className="text-sm text-secondary">
            {activeTab === 'available' && 'Create a lobby to start playing!'}
            {activeTab === 'in-progress' && 'Games will appear here when they start'}
            {activeTab === 'completed' && 'Completed games will be listed here'}
          </p>
        </div>
      )}

      {!isLoading && !error && filteredLobbies.length > 0 && (
        <>
          {activeTab === 'completed' ? (
            <div className="completed-games-table-container">
              <table className="completed-games-table">
                <thead>
                  <tr>
                    <th>Game Name</th>
                    <th>Started</th>
                    <th>Ended</th>
                    <th>Winner</th>
                    <th>Loser</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredLobbies.map((lobby) => (
                    <tr key={lobby.lobbyId}>
                      <td>{formatLobbyTitle(lobby)}</td>
                      <td>
                        {lobby.startedAt 
                          ? new Date(lobby.startedAt).toLocaleString() 
                          : 'N/A'}
                      </td>
                      <td>
                        {lobby.endedAt 
                          ? new Date(lobby.endedAt).toLocaleString() 
                          : 'N/A'}
                      </td>
                      <td>
                        {lobby.winnerId ? (
                          <span className="winner-cell">
                            👑 <PlayerName id={lobby.winnerId} name={lobby.winnerName} />
                          </span>
                        ) : (
                          <span className="draw-cell">Draw</span>
                        )}
                      </td>
                      <td>
                        {lobby.loserId ? (
                          <PlayerName id={lobby.loserId} name={lobby.loserName} />
                        ) : (lobby.winnerId ? '-' : 'Draw')}
                      </td>
                      <td>
                        <button 
                          onClick={() => handleViewLobby(lobby.lobbyId)} 
                          className="btn-table-action"
                        >
                          View Details
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="lobbies-grid">
              {filteredLobbies.map((lobby) => (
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
        </>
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
