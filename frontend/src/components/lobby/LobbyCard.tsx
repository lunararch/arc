import type { Lobby } from '../../types/lobby';
import { LobbyStatus } from '../../types/lobby';

interface LobbyCardProps {
  lobby: Lobby;
  currentUserId: string | undefined;
  onJoin: (lobbyId: string) => void;
  onView: (lobbyId: string) => void;
}

export default function LobbyCard({ lobby, currentUserId, onJoin, onView }: LobbyCardProps) {
  const isHost = lobby.hostUserId === currentUserId;
  const participants = lobby.participantIds || [];
  const readyParticipants = lobby.readyParticipantIds || [];
  const isParticipant = participants.includes(currentUserId || '');
  const canJoin = lobby.status === LobbyStatus.WAITING && !isParticipant && participants.length < lobby.maxPlayers;
  
  const statusColors = {
    [LobbyStatus.WAITING]: 'status-waiting',
    [LobbyStatus.FULL]: 'status-full',
    [LobbyStatus.IN_PROGRESS]: 'status-in-progress',
    [LobbyStatus.COMPLETED]: 'status-completed',
  };

  return (
    <div className="lobby-card">
      <div className="lobby-header">
        <h3>{lobby.name}</h3>
        <span className={`status-badge ${statusColors[lobby.status]}`}>
          {lobby.status}
        </span>
      </div>

      <div className="lobby-info">
        <div className="info-row">
          <span className="label">Players:</span>
          <span className="value">
            {participants.length} / {lobby.maxPlayers}
            {lobby.minPlayers > 1 && ` (min: ${lobby.minPlayers})`}
          </span>
        </div>

        {readyParticipants.length > 0 && (
          <div className="info-row">
            <span className="label">Ready:</span>
            <span className="value">
              {readyParticipants.length} / {participants.length}
            </span>
          </div>
        )}

        {lobby.allPlayersReady && (
          <div className="info-row ready-indicator">
            ✅ All players ready!
          </div>
        )}

        {isHost && (
          <div className="info-row">
            <span className="host-badge">👑 Host</span>
          </div>
        )}
      </div>

      <div className="lobby-actions">
        {canJoin && (
          <button onClick={() => onJoin(lobby.lobbyId)} className="btn-primary">
            Join Lobby
          </button>
        )}
        {isParticipant && (
          <button onClick={() => onView(lobby.lobbyId)} className="btn-secondary">
            View Lobby
          </button>
        )}
        {!canJoin && !isParticipant && (
          <button onClick={() => onView(lobby.lobbyId)} className="btn-secondary">
            View Details
          </button>
        )}
      </div>
    </div>
  );
}
