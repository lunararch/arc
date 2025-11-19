import type { Lobby } from '../../types/lobby';
import { LobbyStatus } from '../../types/lobby';
import PlayerName from './PlayerName';
import formatLobbyTitle from './lobbyUtils';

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
        <h3>{formatLobbyTitle(lobby)}</h3>
        <span className={`status-badge ${statusColors[lobby.status]}`}>
          {lobby.status}
        </span>
      </div>

      <div className="lobby-info">
        {lobby.status === LobbyStatus.COMPLETED && participants.length > 0 && (
          <div className="info-row">
            <span className="label">Players:</span>
            <div className="participants-compact">
              {Array.from({ length: lobby.maxPlayers }).map((_, idx) => {
                const participantId = participants[idx];
                return (
                  <div key={idx} className="participant-compact" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <div style={{ display: 'inline-flex', alignItems: 'center' }}>
                    </div>
                    {participantId ? (
                      <>
                        {participantId === lobby.winnerId && '👑 '}
                        <PlayerName id={participantId} name={participantId === lobby.winnerId ? lobby.winnerName : undefined} />
                        {participantId === lobby.winnerId && ' (Winner)'}
                      </>
                    ) : (
                      <span style={{ color: 'var(--color-text-secondary)' }}>Open slot</span>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {lobby.status !== LobbyStatus.COMPLETED && (
          <div className="info-row">
            <span className="label">Players:</span>
            <span className="value">
              {participants.length} / {lobby.maxPlayers}
              {lobby.minPlayers > 1 && ` (min: ${lobby.minPlayers})`}
            </span>
          </div>
        )}

        {readyParticipants.length > 0 && lobby.status !== LobbyStatus.COMPLETED && (
          <div className="info-row">
            <span className="label">Ready:</span>
            <span className="value">
              {readyParticipants.length} / {participants.length}
            </span>
          </div>
        )}

        {lobby.allPlayersReady && lobby.status !== LobbyStatus.COMPLETED && (
          <div className="info-row ready-indicator">
            ✅ All players ready!
          </div>
        )}

        {isHost && lobby.status !== LobbyStatus.COMPLETED && (
          <div className="info-row">
            <span className="host-badge">👑 Host</span>
          </div>
        )}

        {lobby.status === LobbyStatus.COMPLETED && lobby.endedAt && (
          <div className="info-row">
            <span className="label">Finished:</span>
            <span className="value">{new Date(lobby.endedAt).toLocaleString()}</span>
          </div>
        )}
      </div>

      <div className="lobby-actions">
        {canJoin && (
          <button onClick={() => onJoin(lobby.lobbyId)} className="btn-primary">
            Join Lobby
          </button>
        )}
        {isParticipant && lobby.status !== LobbyStatus.COMPLETED && (
          <button onClick={() => onView(lobby.lobbyId)} className="btn-secondary">
            View Lobby
          </button>
        )}
        {(!canJoin && !isParticipant) || lobby.status === LobbyStatus.COMPLETED ? (
          <button onClick={() => onView(lobby.lobbyId)} className="btn-secondary">
            View Details
          </button>
        ) : null}
      </div>
    </div>
  );
}
