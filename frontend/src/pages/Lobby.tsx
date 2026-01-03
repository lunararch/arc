import {QueryClient, QueryClientProvider} from '@tanstack/react-query';
import {useState} from 'react';
import {
    Alert,
    Backdrop,
    Box,
    Button,
    CircularProgress,
    Grid,
    Paper,
    Tab,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Tabs,
    Typography
} from '@mui/material';
import {Add, ArrowBack} from '@mui/icons-material';
import CreateLobbyModal from '../components/lobby/CreateLobbyModal';
import LobbyCard from '../components/lobby/LobbyCard';
import LobbyDetail from '../components/lobby/LobbyDetail';
import PlayerName from '../components/lobby/PlayerName';
import PendingLobbyInvites from '../components/lobby/PendingLobbyInvites';
import {useCreateLobby, useCurrentUserId, useJoinLobby, useLobbies} from '../hooks';
import type {CreateLobbyRequest} from '../types/lobby';
import {LobbyStatus} from '../types/lobby';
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

    const handleInviteAccepted = (lobbyId: string) => {
        setSelectedLobbyId(lobbyId);
    };

    const tabCounts = {
        available: lobbies.filter(l => l.status === LobbyStatus.WAITING || l.status === LobbyStatus.FULL).length,
        inProgress: lobbies.filter(l => l.status === LobbyStatus.IN_PROGRESS).length,
        completed: lobbies.filter(l => l.status === LobbyStatus.COMPLETED).length
    };

  return (
      <Box sx={{p: 3}}>
          <Box sx={{
              display: 'flex', 
              justifyContent: 'space-between', 
              alignItems: 'center', 
              mb: 4,
              pb: 3,
              borderBottom: '1px solid rgba(192, 132, 252, 0.15)',
          }}>
              <Box sx={{display: 'flex', alignItems: 'center', gap: 2}}>
          {onBack && (
              <Button
                  onClick={onBack}
                  startIcon={<ArrowBack/>}
                  variant="outlined"
                  sx={{
                      borderColor: 'rgba(192, 132, 252, 0.4)',
                      '&:hover': { borderColor: '#C084FC' }
                  }}
              >
                  Back to Games
              </Button>
          )}
                  <Typography 
                      variant="h4"
                      sx={{
                          background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                          backgroundClip: 'text',
                          WebkitBackgroundClip: 'text',
                          WebkitTextFillColor: 'transparent',
                          fontWeight: 700,
                      }}
                  >
                      🎮 Game Lobbies
                  </Typography>
              </Box>
              <Button
                  onClick={() => setShowCreateModal(true)}
                  startIcon={<Add/>}
                  variant="contained"
                  sx={{
                      background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                      px: 3,
                      '&:hover': {
                          background: 'linear-gradient(135deg, #9333EA 0%, #7C3AED 100%)',
                      },
                  }}
              >
                  Create Lobby
              </Button>
          </Box>

          <Box sx={{mb: 3}}>
              <PendingLobbyInvites onAccepted={handleInviteAccepted}/>
          </Box>

          <Box sx={{
              background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
              backdropFilter: 'blur(12px)',
              border: '1px solid rgba(192, 132, 252, 0.15)',
              borderRadius: 3,
              p: 1,
              mb: 3,
          }}>
              <Tabs
                  value={activeTab}
                  onChange={(_, newValue) => setActiveTab(newValue)}
                  sx={{
                      '& .MuiTab-root': {
                          minHeight: 48,
                      },
                  }}
              >
                  <Tab
                      label={`Looking for Players (${tabCounts.available})`}
                      value="available"
                  />
                  <Tab
                      label={`In Progress (${tabCounts.inProgress})`}
                      value="in-progress"
                  />
                  <Tab
                      label={`Completed (${tabCounts.completed})`}
                      value="completed"
                  />
              </Tabs>
          </Box>

          {isLoading && (
              <Box sx={{display: 'flex', justifyContent: 'center', py: 8}}>
                  <CircularProgress/>
              </Box>
          )}

          {error && (
              <Alert severity="error">Error loading lobbies: {error.message}</Alert>
          )}

      {!isLoading && !error && filteredLobbies.length === 0 && (
          <Box sx={{
              textAlign: 'center', 
              py: 10,
              background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
              backdropFilter: 'blur(8px)',
              border: '1px solid rgba(192, 132, 252, 0.15)',
              borderRadius: 3,
          }}>
              <Typography variant="h4" sx={{ mb: 2, opacity: 0.6 }}>
            {activeTab === 'available' && '🎮'}
            {activeTab === 'in-progress' && '⏳'}
            {activeTab === 'completed' && '✅'}
              </Typography>
              <Typography variant="h6" color="text.secondary" gutterBottom>
            {activeTab === 'available' && 'No lobbies looking for players'}
            {activeTab === 'in-progress' && 'No games in progress'}
            {activeTab === 'completed' && 'No completed games'}
              </Typography>
              <Typography color="text.disabled">
            {activeTab === 'available' && 'Create a lobby to start playing!'}
            {activeTab === 'in-progress' && 'Games will appear here when they start'}
            {activeTab === 'completed' && 'Completed games will be listed here'}
              </Typography>
          </Box>
      )}

      {!isLoading && !error && filteredLobbies.length > 0 && (
        <>
          {activeTab === 'completed' ? (
              <TableContainer component={Paper} sx={{
                  background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                  backdropFilter: 'blur(12px)',
                  border: '1px solid rgba(192, 132, 252, 0.15)',
                  borderRadius: 3,
              }}>
                  <Table>
                      <TableHead>
                          <TableRow>
                              <TableCell>Game Name</TableCell>
                              <TableCell>Started</TableCell>
                              <TableCell>Ended</TableCell>
                              <TableCell>Winner</TableCell>
                              <TableCell>Loser</TableCell>
                          </TableRow>
                      </TableHead>
                      <TableBody>
                  {filteredLobbies.map((lobby) => (
                      <TableRow key={lobby.lobbyId} hover>
                          <TableCell>{formatLobbyTitle(lobby)}</TableCell>
                          <TableCell>
                        {lobby.startedAt 
                          ? new Date(lobby.startedAt).toLocaleString() 
                          : 'N/A'}
                          </TableCell>
                          <TableCell>
                        {lobby.endedAt 
                          ? new Date(lobby.endedAt).toLocaleString() 
                          : 'N/A'}
                          </TableCell>
                          <TableCell>
                        {lobby.winnerId ? (
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
                            👑 <PlayerName id={lobby.winnerId} name={lobby.winnerName} />
                            </Box>
                        ) : (
                            <Typography color="text.secondary">Draw</Typography>
                        )}
                          </TableCell>
                          <TableCell>
                        {lobby.loserId ? (
                          <PlayerName id={lobby.loserId} name={lobby.loserName} />
                        ) : (lobby.winnerId ? '-' : 'Draw')}
                          </TableCell>
                      </TableRow>
                  ))}
                      </TableBody>
                  </Table>
              </TableContainer>
          ) : (
              <Grid container spacing={3}>
              {filteredLobbies.map((lobby) => (
                  <Grid size={{xs: 12, sm: 6, md: 4}} key={lobby.lobbyId}>
                      <LobbyCard
                          lobby={lobby}
                          currentUserId={currentUserId}
                          onJoin={handleJoinLobby}
                          onView={handleViewLobby}
                      />
                  </Grid>
              ))}
              </Grid>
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

          <Backdrop open={createMutation.isPending || joinMutation.isPending} sx={{zIndex: 1300}}>
              <Box sx={{textAlign: 'center'}}>
                  <CircularProgress/>
                  <Typography sx={{mt: 2}}>
                      {createMutation.isPending ? 'Creating lobby...' : 'Joining lobby...'}
                  </Typography>
              </Box>
          </Backdrop>
      </Box>
  );
}

export default function LobbyPage({ gameId, onBack }: { gameId: string; onBack?: () => void }) {
  return (
    <QueryClientProvider client={queryClient}>
      <LobbyPageContent gameId={gameId} onBack={onBack} />
    </QueryClientProvider>
  );
}
