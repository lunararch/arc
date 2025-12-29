import {useState} from 'react';
import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    Divider,
    Grid,
    Stack,
    Typography,
} from '@mui/material';
import {PersonAdd} from '@mui/icons-material';
import {useQueryClient} from '@tanstack/react-query';
import {lobbyApi} from '../../services/lobbyApi';
import {LobbyStatus} from '../../types/lobby';
import LobbyCountdown from './LobbyCountdown';
import InviteFriendDialog from './InviteFriendDialog';
import {
    useAutoStartCheck,
    useGameRedirect,
    useIsHost,
    useIsParticipant,
    useIsReady,
    useLeaveLobby,
    useLobby,
    useSetReady,
    useStartGame,
    useStopPollingOnGameStart
} from '../../hooks';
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
    const [inviteDialogOpen, setInviteDialogOpen] = useState(false);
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

    if (isLoading) {
        return (
            <Box display="flex" justifyContent="center" alignItems="center" py={4}>
                <CircularProgress/>
                <Typography ml={2}>Loading lobby...</Typography>
            </Box>
        );
    }

    if (error) {
        return (
            <Alert severity="error">
                Error loading lobby: {error.message}
            </Alert>
        );
    }

    if (!lobby) {
        return <Alert severity="error">Lobby not found</Alert>;
    }

    const participants = lobby.participantIds || [];
    const readyParticipants = lobby.readyParticipantIds || [];
    const canStart = isHost && participants.length >= lobby.minPlayers &&
        (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL);

    const statusColors = {
        [LobbyStatus.WAITING]: 'warning',
        [LobbyStatus.FULL]: 'info',
        [LobbyStatus.IN_PROGRESS]: 'primary',
        [LobbyStatus.COMPLETED]: 'success',
    } as const;

    const canInvite = isParticipant &&
        (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) &&
        participants.length < lobby.maxPlayers;

    return (
        <Box>
            <Stack direction="row" spacing={2} alignItems="center" mb={3}>
                <Button onClick={onBack} variant="outlined">
                    ← Back
                </Button>
                <Typography variant="h4" flexGrow={1}>
                    {formatLobbyTitle(lobby)}
                </Typography>
                {canInvite && (
                    <Button
                        variant="contained"
                        color="secondary"
                        startIcon={<PersonAdd/>}
                        onClick={() => setInviteDialogOpen(true)}
                    >
                        Invite Friends
                    </Button>
                )}
                <Chip label={lobby.status} color={statusColors[lobby.status]}/>
            </Stack>

            <Stack spacing={3}>
                <Card>
                    <CardContent>
                        <Typography variant="h6" gutterBottom>
                            Lobby Information
                        </Typography>
                        <Grid container spacing={2}>
                            <Grid size={{xs: 12, sm: 6}}>
                                <Typography variant="caption" color="text.secondary">
                                    Game:
                                </Typography>
                                <Typography variant="body1">{lobby.gameId}</Typography>
                            </Grid>
                            <Grid size={{xs: 12, sm: 6}}>
                                <Typography variant="caption" color="text.secondary">
                                    Players:
                                </Typography>
                                <Typography variant="body1">
                                    {participants.length} / {lobby.maxPlayers}
                                    {lobby.minPlayers > 1 && ` (min: ${lobby.minPlayers})`}
                                </Typography>
                            </Grid>
                            <Grid size={{xs: 12, sm: 6}}>
                                <Typography variant="caption" color="text.secondary">
                                    Status:
                                </Typography>
                                <Typography variant="body1">{lobby.status}</Typography>
                            </Grid>
                            {lobby.startedAt && (
                                <Grid size={{xs: 12, sm: 6}}>
                                    <Typography variant="caption" color="text.secondary">
                                        Started:
                                    </Typography>
                                    <Typography variant="body1">
                                        {new Date(lobby.startedAt).toLocaleString()}
                                    </Typography>
                                </Grid>
                            )}
                        </Grid>
                    </CardContent>
                </Card>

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

                <Card>
                    <CardContent>
                        <Typography variant="h6" gutterBottom>
                            Participants ({participants.length})
                        </Typography>
                        <Stack spacing={2} divider={<Divider/>}>
                            {Array.from({ length: lobby.maxPlayers }).map((_, idx) => {
                                const participantId = participants[idx];
                                return (
                                    <Stack
                                        key={idx}
                                        direction="row"
                                        justifyContent="space-between"
                                        alignItems="center"
                                    >
                                        <Stack direction="row" alignItems="center" spacing={1.5}>
                                            <PlayerAvatar id={participantId} size={44} />
                                            <Typography>
                                                {participantId === lobby.hostUserId && '👑 '}
                                                <PlayerName
                                                    id={participantId}
                                                    name={participantId === lobby.winnerId ? lobby.winnerName : undefined}
                                                />
                                            </Typography>
                                        </Stack>
                                        {participantId && readyParticipants.includes(participantId) && (
                                            <Chip label="✓ Ready" color="success" size="small"/>
                                        )}
                                    </Stack>
                                );
                            })}
                        </Stack>
                    </CardContent>
                </Card>

                {lobby.allPlayersReady && (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) && (
                    <Alert severity="success">
                        🎮 All players are ready! {isHost ? 'Start the game!' : 'Waiting for host to start...'}
                    </Alert>
                )}

                {lobby.readyStartTime && !lobby.allPlayersReady && (
                    <Alert severity="info">
                        ⏱️ Auto-start timer active (started at {new Date(lobby.readyStartTime).toLocaleTimeString()})
                    </Alert>
                )}

                {isParticipant && (lobby.status === LobbyStatus.WAITING || lobby.status === LobbyStatus.FULL) && (
                    <Stack direction="row" spacing={2}>
                        <Button
                            onClick={() => readyMutation.mutate(!isReady)}
                            disabled={readyMutation.isPending}
                            variant={isReady ? 'outlined' : 'contained'}
                            fullWidth
                        >
                            {readyMutation.isPending ? 'Updating...' : isReady ? 'Unready' : 'Ready Up'}
                        </Button>

                        {isHost && canStart && (
                            <Button
                                onClick={() => startMutation.mutate()}
                                disabled={startMutation.isPending}
                                variant="contained"
                                color="success"
                                fullWidth
                            >
                                {startMutation.isPending ? 'Starting...' : 'Start Game'}
                            </Button>
                        )}

                        <Button
                            onClick={() => leaveMutation.mutate(lobbyId)}
                            disabled={leaveMutation.isPending}
                            variant="contained"
                            color="error"
                            fullWidth
                        >
                            {leaveMutation.isPending ? 'Leaving...' : 'Leave Lobby'}
                        </Button>
                    </Stack>
                )}

                {lobby.status === LobbyStatus.IN_PROGRESS && (
                    <Alert severity="info">
                        <Typography variant="h6" gutterBottom>
                            🎮 Game in Progress
                        </Typography>
                        <Typography>The game is currently being played.</Typography>
                    </Alert>
                )}

                {lobby.status === LobbyStatus.COMPLETED && (
                    <Card>
                        <CardContent>
                            <Typography variant="h6" gutterBottom>
                                ✅ Game Completed
                            </Typography>
                            {lobby.winnerId && (
                                <Alert severity="success" sx={{mb: 2}}>
                                    🏆 Winner: <PlayerName id={lobby.winnerId} name={lobby.winnerName}/>
                                </Alert>
                            )}
                            {!lobby.winnerId && lobby.loserId === null && (
                                <Typography>🤝 Game ended in a draw</Typography>
                            )}
                            {lobby.endedAt && (
                                <Typography color="text.secondary">
                                    Finished at {new Date(lobby.endedAt).toLocaleString()}
                                </Typography>
                            )}
                            <Box mt={2}>
                                <GameMoveViewer
                                    gameId={lobby.lobbyId}
                                    fallbackId={lobby.lobbyId}
                                    gameType={lobby.gameId}
                                />
                            </Box>
                        </CardContent>
                    </Card>
                )}
            </Stack>

            <InviteFriendDialog
                open={inviteDialogOpen}
                onClose={() => setInviteDialogOpen(false)}
                lobby={lobby}
            />
        </Box>
    );
}
