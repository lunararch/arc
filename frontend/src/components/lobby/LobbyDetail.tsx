import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { lobbyApi } from '../../services/lobbyApi';
import { LobbyStatus } from '../../types/lobby';
import LobbyCountdown from './LobbyCountdown';
import { useLobby } from '../../hooks/useLobbyQueries';
import { 
  useLeaveLobby, 
  useSetReady, 
  useStartGame, 
  useDeleteLobby 
} from '../../hooks/useLobbyMutations';
import { useAutoStartCheck, useStopPollingOnGameStart } from '../../hooks/useLobbyEffects';
import { useIsHost, useIsParticipant, useIsReady } from '../../hooks/useLobbyUser';

interface LobbyDetailProps {
  lobbyId: string;
  currentUserId: string;
  onBack: () => void;
}

export default function LobbyDetail({ lobbyId, currentUserId, onBack }: LobbyDetailProps) {
  const queryClient = useQueryClient();
  const [autoRefresh, setAutoRefresh] = useState(true);

  // Query lobby details with custom hook
  const { data: lobby, isLoading, error } = useLobby(lobbyId, autoRefresh ? 2000 : undefined);

  // Check if user has specific roles
  const isHost = useIsHost(lobby?.hostUserId);
  const isParticipant = useIsParticipant(lobby?.participantIds);
  const isReady = useIsReady(lobby?.readyParticipantIds);

  // Auto-start check and polling control
  useAutoStartCheck(lobbyId, lobby?.status);
  useStopPollingOnGameStart(lobby?.status, setAutoRefresh);

  // Mutations with custom hooks
  const leaveMutation = useLeaveLobby(onBack);
  const readyMutation = useSetReady(lobbyId);
  const startMutation = useStartGame(lobbyId);
  const deleteMutation = useDeleteLobby(onBack);

  if (isLoading) return <div className="loading">Loading lobby...</div>;
  if (error) return <div className="error">Error loading lobby: {error.message}</div>;
  if (!lobby) return <div className="error">Lobby not found</div>;

  const participants = lobby.participantIds || [];
  const readyParticipants = lobby.readyParticipantIds || [];
  const canStart = isHost && participants.length >= lobby.minPlayers && 
                   (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL);

  const getStatusColor = (status: LobbyStatus) => {
    switch (status) {
      case LobbyStatus.WAITING: return 'status-waiting';
      case LobbyStatus.FULL: return 'status-full';
      case LobbyStatus.IN_PROGRESS: return 'status-in-progress';
      case LobbyStatus.COMPLETED: return 'status-completed';
    }
  };

  return (
    <div className="lobby-detail">
      <div className="lobby-detail-header">
        <button onClick={onBack} className="btn-back">← Back</button>
        <h2>{lobby.name}</h2>
        <span className={`status-badge ${getStatusColor(lobby.status)}`}>
          {lobby.status}
        </span>
      </div>

      <div className="lobby-detail-content">
        <div className="lobby-info-section">
          <h3>Lobby Information</h3>
          <div className="info-grid">
            <div className="info-item">
              <span className="label">Game:</span>
              <span className="value">{lobby.gameId}</span>
            </div>
            <div className="info-item">
              <span className="label">Players:</span>
              <span className="value">
                {participants.length} / {lobby.maxPlayers}
                {lobby.minPlayers > 1 && ` (min: ${lobby.minPlayers})`}
              </span>
            </div>
            <div className="info-item">
              <span className="label">Status:</span>
              <span className="value">{lobby.status}</span>
            </div>
            {lobby.startedAt && (
              <div className="info-item">
                <span className="label">Started:</span>
                <span className="value">{new Date(lobby.startedAt).toLocaleString()}</span>
              </div>
            )}
          </div>
        </div>

        {/* Always show countdown timer when lobby is waiting or full */}
        {(lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) && (
          <LobbyCountdown 
            createdAt={lobby.createdAt}
            durationSeconds={60}
            onExpire={() => {
              console.log('Timer expired, checking auto-start...');
              lobbyApi.checkAutoStart(lobbyId).then(() => {
                queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
              });
            }}
          />
        )}

        <div className="participants-section">
          <h3>Participants ({participants.length})</h3>
          <div className="participants-list">
            {participants.map((participantId: string) => (
              <div key={participantId} className="participant-item">
                <span className="participant-name">
                  {participantId === lobby.hostUserId && '👑 '}
                  {participantId === currentUserId ? 'You' : participantId.substring(0, 8)}
                </span>
                {readyParticipants.includes(participantId) && (
                  <span className="ready-badge">✓ Ready</span>
                )}
              </div>
            ))}
          </div>
        </div>

        {lobby.allPlayersReady && (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) && (
          <div className="all-ready-banner">
            🎮 All players are ready! {isHost ? 'Start the game!' : 'Waiting for host to start...'}
          </div>
        )}

        {lobby.readyStartTime && !lobby.allPlayersReady && (
          <div className="timer-banner">
            ⏱️ Auto-start timer active (started at {new Date(lobby.readyStartTime).toLocaleTimeString()})
          </div>
        )}

        {isParticipant && (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) && (
          <div className="lobby-actions">
            <button
              onClick={() => readyMutation.mutate(!isReady)}
              disabled={readyMutation.isPending}
              className={isReady ? 'btn-secondary' : 'btn-primary'}
            >
              {readyMutation.isPending ? 'Updating...' : isReady ? 'Unready' : 'Ready Up'}
            </button>

            {isHost && canStart && (
              <button
                onClick={() => startMutation.mutate()}
                disabled={startMutation.isPending}
                className="btn-start"
              >
                {startMutation.isPending ? 'Starting...' : 'Start Game'}
              </button>
            )}

            <button
              onClick={() => leaveMutation.mutate(lobbyId)}
              disabled={leaveMutation.isPending}
              className="btn-danger"
            >
              {leaveMutation.isPending ? 'Leaving...' : 'Leave Lobby'}
            </button>

            {isHost && (
              <button
                onClick={() => deleteMutation.mutate(lobbyId)}
                disabled={deleteMutation.isPending}
                className="btn-danger"
              >
                {deleteMutation.isPending ? 'Deleting...' : 'Delete Lobby'}
              </button>
            )}
          </div>
        )}

        {lobby.status === LobbyStatus.IN_PROGRESS && (
          <div className="game-in-progress">
            <h3>🎮 Game in Progress</h3>
            <p>The game is currently being played.</p>
          </div>
        )}

        {lobby.status === LobbyStatus.COMPLETED && (
          <div className="game-completed">
            <h3>✅ Game Completed</h3>
            {lobby.endedAt && (
              <p>Finished at {new Date(lobby.endedAt).toLocaleString()}</p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
