import {useState} from 'react';
import {useQueryClient} from '@tanstack/react-query';
import {lobbyApi} from '../../services/lobbyApi';
import {LobbyStatus} from '../../types/lobby';
import LobbyCountdown from './LobbyCountdown';
import {useLobby} from '../../hooks';
import {useLeaveLobby, useSetReady, useStartGame} from '../../hooks';
import {useAutoStartCheck, useStopPollingOnGameStart, useGameRedirect} from '../../hooks';
import {useIsHost, useIsParticipant, useIsReady} from '../../hooks';
import {useActiveGame} from '../../context/ActiveGameContext';
import PlayerName from './PlayerName';
import formatLobbyTitle from './lobbyUtils';
import PlayerAvatar from './PlayerAvatar';
import GameMoveViewer from './GameMoveViewer';

interface LobbyDetailProps {
    lobbyId: string;
    onBack: () => void;
}

export default function LobbyDetail({lobbyId, onBack}: LobbyDetailProps) {
    const queryClient = useQueryClient();
    const [autoRefresh, setAutoRefresh] = useState(true);
    const { startGame } = useActiveGame();

    const {data: lobby, isLoading, error} = useLobby(lobbyId, autoRefresh ? 2000 : undefined);

    const isHost = useIsHost(lobby?.hostUserId);
    const isParticipant = useIsParticipant(lobby?.participantIds);
    const isReady = useIsReady(lobby?.readyParticipantIds);

    useAutoStartCheck(lobbyId, lobby?.status);
    useStopPollingOnGameStart(lobby?.status, setAutoRefresh);

    useGameRedirect(lobbyId, lobby?.gameId, lobby?.status, lobby?.participantIds, lobby?.maxPlayers, startGame);

    const leaveMutation = useLeaveLobby(onBack);
    const readyMutation = useSetReady(lobbyId);
    const startMutation = useStartGame(lobbyId);


    if (isLoading) return <div className="loading">Loading lobby...</div>;
    if (error) return <div className="error">Error loading lobby: {error.message}</div>;
    if (!lobby) return <div className="error">Lobby not found</div>;

    const participants = lobby.participantIds || [];
    const readyParticipants = lobby.readyParticipantIds || [];
    const canStart = isHost && participants.length >= lobby.minPlayers &&
        (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL);

    const getStatusColor = (status: LobbyStatus) => {
        switch (status) {
            case LobbyStatus.WAITING:
                return 'status-waiting';
            case LobbyStatus.FULL:
                return 'status-full';
            case LobbyStatus.IN_PROGRESS:
                return 'status-in-progress';
            case LobbyStatus.COMPLETED:
                return 'status-completed';
        }
    };

    return (
        <div className="lobby-detail">
            <div className="lobby-detail-header">
                <button onClick={onBack} className="btn-back">← Back</button>
                <h2>{formatLobbyTitle(lobby)}</h2>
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

                {(lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) && (
                    <LobbyCountdown
                        createdAt={lobby.readyStartTime || lobby.createdAt}
                        durationSeconds={60}
                        onExpire={() => {
                            console.log('Timer expired, checking auto-start...');
                            lobbyApi.checkAutoStart(lobbyId).then(() => {
                                queryClient.invalidateQueries({queryKey: ['lobby', lobbyId]});
                            });
                        }}
                    />
                )}

                <div className="participants-section">
                    <h3>Participants ({participants.length})</h3>
                    <div className="participants-list">
                            {Array.from({ length: lobby.maxPlayers }).map((_, idx) => {
                                const participantId = participants[idx];
                                return (
                                    <div key={idx} className="participant-item">
                                        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                                            <PlayerAvatar id={participantId} size={44} />
                                            <span className="participant-name">
                                              {participantId === lobby.hostUserId && '👑 '}
                                                <PlayerName id={participantId} name={
                                                    participantId === lobby.winnerId ? lobby.winnerName : undefined
                                                }/>
                                            </span>
                                        </div>
                                        {participantId && readyParticipants.includes(participantId) && (
                                            <span className="ready-badge">✓ Ready</span>
                                        )}
                                    </div>
                                );
                            })}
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
                        {lobby.winnerId && (
                            <div className="winner-announcement">
                                <p>🏆 Winner: <PlayerName id={lobby.winnerId} name={lobby.winnerName}/></p>
                            </div>
                        )}
                        {!lobby.winnerId && lobby.loserId === null && (
                            <p>🤝 Game ended in a draw</p>
                        )}
                        {lobby.endedAt && (
                            <p>Finished at {new Date(lobby.endedAt).toLocaleString()}</p>
                        )}
                        {lobby.externalGameId && (
                            <div className="completed-move-viewer">
                                <GameMoveViewer 
                                    gameId={lobby.externalGameId} 
                                    fallbackId={lobby.lobbyId}
                                    gameType={lobby.gameId}
                                />
                            </div>
                        )}
                    </div>
                )}
            </div>
        </div>
    );
}
