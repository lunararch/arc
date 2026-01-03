import {Box, Button, Card, CardActions, CardContent, Chip, Stack, Typography} from '@mui/material';
import type {Lobby} from '../../types/lobby';
import {LobbyStatus} from '../../types/lobby';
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
      [LobbyStatus.WAITING]: 'warning',
      [LobbyStatus.FULL]: 'info',
      [LobbyStatus.IN_PROGRESS]: 'primary',
      [LobbyStatus.COMPLETED]: 'success',
  } as const;

  return (
      <Card sx={{
          background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
          backdropFilter: 'blur(12px)',
          border: '1px solid rgba(192, 132, 252, 0.2)',
          borderRadius: 3,
          transition: 'all 0.3s ease',
          '&:hover': {
              borderColor: 'rgba(192, 132, 252, 0.4)',
              boxShadow: '0 12px 30px rgba(192, 132, 252, 0.15)',
              transform: 'translateY(-4px)',
          },
      }}>
          <CardContent>
              <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
                  <Typography variant="h6">{formatLobbyTitle(lobby)}</Typography>
                  <Chip
                      label={lobby.status}
                      color={statusColors[lobby.status]}
                      size="small"
                  />
              </Stack>

              <Stack spacing={1}>
                  {lobby.status === LobbyStatus.COMPLETED && participants.length > 0 && (
                      <Box>
                          <Typography variant="caption" color="text.secondary">Players:</Typography>
                          <Stack spacing={0.5} mt={0.5}>
                              {Array.from({length: lobby.maxPlayers}).map((_, idx) => {
                                  const participantId = participants[idx];
                                  return (
                                      <Box key={idx} display="flex" alignItems="center" gap={1}>
                                          {participantId ? (
                                              <>
                                                  {participantId === lobby.winnerId && '👑 '}
                                                  <PlayerName id={participantId}
                                                              name={participantId === lobby.winnerId ? lobby.winnerName : undefined}/>
                                                  {participantId === lobby.winnerId && <Typography variant="caption"
                                                                                                   color="success.main">(Winner)</Typography>}
                                              </>
                                          ) : (
                                              <Typography variant="body2" color="text.secondary">Open slot</Typography>
                                          )}
                                      </Box>
                                  );
                              })}
                          </Stack>
                      </Box>
                  )}

                  {lobby.status !== LobbyStatus.COMPLETED && (
                      <Box>
                          <Typography variant="caption" color="text.secondary">Players: </Typography>
                          <Typography variant="body2" component="span">
                              {participants.length} / {lobby.maxPlayers}
                              {lobby.minPlayers > 1 && ` (min: ${lobby.minPlayers})`}
                          </Typography>
                      </Box>
                  )}

                  {readyParticipants.length > 0 && lobby.status !== LobbyStatus.COMPLETED && (
                      <Box>
                          <Typography variant="caption" color="text.secondary">Ready: </Typography>
                          <Typography variant="body2" component="span">
                              {readyParticipants.length} / {participants.length}
                          </Typography>
                      </Box>
                  )}

                  {lobby.allPlayersReady && lobby.status !== LobbyStatus.COMPLETED && (
                      <Chip label="✅ All players ready!" color="success" size="small"/>
                  )}

                  {isHost && lobby.status !== LobbyStatus.COMPLETED && (
                      <Chip label="👑 Host" size="small" variant="outlined"/>
                  )}

                  {lobby.status === LobbyStatus.COMPLETED && lobby.endedAt && (
                      <Box>
                          <Typography variant="caption" color="text.secondary">Finished: </Typography>
                          <Typography variant="body2" component="span">
                              {new Date(lobby.endedAt).toLocaleString()}
                          </Typography>
                      </Box>
                  )}
              </Stack>
          </CardContent>

          <CardActions>
              <Stack direction="row" spacing={1} width="100%">
                  {canJoin && (
                      <Button onClick={() => onJoin(lobby.lobbyId)} variant="contained" fullWidth>
                          Join Lobby
                      </Button>
                  )}
                  {isParticipant && lobby.status !== LobbyStatus.COMPLETED && (
                      <Button onClick={() => onView(lobby.lobbyId)} variant="outlined" fullWidth>
                          View Lobby
                      </Button>
                  )}
                  {(!canJoin && !isParticipant) || lobby.status === LobbyStatus.COMPLETED ? (
                      <Button onClick={() => onView(lobby.lobbyId)} variant="outlined" fullWidth>
                          View Details
                      </Button>
                  ) : null}
              </Stack>
          </CardActions>
      </Card>
  );
}
