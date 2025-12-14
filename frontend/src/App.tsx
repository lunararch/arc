import {useEffect, useState} from 'react';
import {
    AppBar,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    Drawer,
    List,
    ListItem,
    ListItemButton,
    ListItemIcon,
    ListItemText,
    Toolbar,
    Typography,
} from '@mui/material';
import {AddCircleOutline, Chat, Gamepad, Inventory, People, Person, Store,} from '@mui/icons-material';
import {useAuth} from './context/AuthContext';
import {GameCatalog} from './components/gameCatalog/GameCatalog';
import {GameRegistrationForm} from './components/admin/GameRegistrationForm';
import {ProfileView} from './components/profile';
import {FriendsPage} from './components/friends';
import {LibraryPage, StorePage} from './components/shop';
import LobbyPage from './pages/Lobby';
import ChatPage from './pages/ChatPage';
import {useProfile} from './hooks';
import {GameHost, Overlay} from './components/overlay';
import {useOverlay} from './context/OverlayContext';
import {useActiveGame} from './context/ActiveGameContext';
import {ThemeSwitcher} from './components/common/ThemeSwitcher';

type View = 'games' | 'register' | 'store' | 'library' | 'friends' | 'lobby' | 'profile' | 'chat';

const DRAWER_WIDTH = 250;

function App() {
    const {authenticated, user, login, logout, isAdmin} = useAuth();
    const {openOverlay} = useOverlay();
    const {activeGame, isGameActive, exitGame} = useActiveGame();
    const {data: profile} = useProfile();

  const getInitialView = (): View => {
      const urlParams = new URLSearchParams(window.location.search);
      const viewParam = urlParams.get('view');
      if (viewParam) {
          const allowed: View[] = ['games', 'register', 'store', 'library', 'friends', 'lobby', 'profile', 'chat'];
          if (allowed.includes(viewParam as View)) {
              return viewParam as View;
          }
      }
    
    const path = window.location.pathname;
    if (path.startsWith('/profile')) return 'profile';
      if (path.startsWith('/shop')) return 'store';
      if (path.startsWith('/library')) return 'library';
      return 'library';
  };

  const [currentView, setCurrentView] = useState<View>(getInitialView);
  const [selectedGameId, setSelectedGameId] = useState<string | null>(null);

  useEffect(() => {
    const handler = (e: Event) => {
      const detail = (e as CustomEvent).detail as View | undefined;
      if (!detail) return;
        const allowed: View[] = ['games', 'register', 'store', 'library', 'friends', 'lobby', 'profile', 'chat'];
      if (allowed.includes(detail)) {
        setCurrentView(detail);
      }
    };

    window.addEventListener('navigate', handler as EventListener);

    return () => window.removeEventListener('navigate', handler as EventListener);
  }, []);

  const handleGameSelect = (gameId: string) => {
    setSelectedGameId(gameId);
    setCurrentView('lobby');
  };

  const handleBackToGames = () => {
    setSelectedGameId(null);
      setCurrentView('library');
  };

  if (isGameActive && activeGame) {
    return (
      <GameHost
        gameUrl={activeGame.gameUrl}
        lobbyId={activeGame.lobbyId}
        gameName={activeGame.gameName}
        gameId={activeGame.gameId}
        participantIds={activeGame.participantIds}
        maxPlayers={activeGame.maxPlayers}
        onExit={exitGame}
      />
    );
  }

  if (!authenticated) {
    return (
        <Box
            sx={{
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                minHeight: '100vh',
                p: 3,
                bgcolor: 'background.default',
            }}
        >
            <Card sx={{maxWidth: 400, width: '100%', textAlign: 'center'}}>
                <CardContent sx={{p: 4}}>
                    <Typography variant="h1" gutterBottom>
                        🎮 Arc Platform
                    </Typography>
                    <Typography variant="body1" color="text.secondary" sx={{mb: 3}}>
                        Board Game Platform
                    </Typography>
                    <Button
                        variant="contained"
                        size="large"
                        fullWidth
                        onClick={login}
                        startIcon={<span>🔐</span>}
                    >
                        Login with Keycloak
                    </Button>
                </CardContent>
            </Card>
            <Box sx={{position: 'fixed', top: 16, right: 16}}>
                <ThemeSwitcher/>
            </Box>
        </Box>
    );
  }

    const navigationItems = [
        {id: 'library' as View, label: 'My Library', icon: <Inventory/>, show: true},
        {id: 'store' as View, label: 'Store', icon: <Store/>, show: true},
        {id: 'games' as View, label: 'Game Catalog', icon: <Gamepad/>, show: true},
        {id: 'register' as View, label: 'Register Game', icon: <AddCircleOutline/>, show: isAdmin()},
        {id: 'friends' as View, label: 'Friends', icon: <People/>, show: true},
        {id: 'chat' as View, label: 'Chat', icon: <Chat/>, show: true},
        {id: 'profile' as View, label: 'Profile', icon: <Person/>, show: true},
    ];

  return (
      <Box sx={{display: 'flex', minHeight: '100vh', bgcolor: 'background.default'}}>
      <Overlay />

          <Drawer
              variant="permanent"
              sx={{
                  width: DRAWER_WIDTH,
                  flexShrink: 0,
                  '& .MuiDrawer-paper': {
                      width: DRAWER_WIDTH,
                      boxSizing: 'border-box',
                      borderRight: 1,
                      borderColor: 'divider',
                  },
              }}
          >
              <Box sx={{p: 2, borderBottom: 1, borderColor: 'divider'}}>
                  <Typography variant="h4" sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                      My dashboard
                  </Typography>
              </Box>

              <List sx={{pt: 1}}>
                  {navigationItems.map((item) =>
                      item.show ? (
                          <ListItem key={item.id} disablePadding>
                              <ListItemButton
                                  selected={currentView === item.id}
                                  onClick={() => setCurrentView(item.id)}
                                  sx={{
                                      borderLeft: 3,
                                      borderColor: currentView === item.id ? 'primary.main' : 'transparent',
                                  }}
                              >
                                  <ListItemIcon sx={{color: 'inherit'}}>{item.icon}</ListItemIcon>
                                  <ListItemText primary={item.label}/>
                              </ListItemButton>
                          </ListItem>
                      ) : null
          )}
              </List>
          </Drawer>

          <Box sx={{flexGrow: 1, display: 'flex', flexDirection: 'column'}}>
              <AppBar
                  position="sticky"
                  color="default"
                  elevation={0}
                  sx={{
                      borderBottom: 1,
                      borderColor: 'divider',
                      bgcolor: 'background.paper',
                  }}
              >
                  <Toolbar sx={{gap: 2}}>
                      <Box sx={{flexGrow: 1}}/>

                      <Chip
                          label="⌨️ Shift+Tab"
              onClick={openOverlay}
                          sx={{cursor: 'pointer'}}
                          variant="outlined"
                      />

                      <ThemeSwitcher/>

                      <Button
              onClick={() => setCurrentView('profile')}
              sx={{
                  textTransform: 'none',
                  color: 'text.primary',
                  gap: 1,
              }}
            >
              {profile?.avatarUrl ? (
                  <Avatar src={profile.avatarUrl} sx={{width: 32, height: 32}}/>
              ) : (
                  <Avatar sx={{width: 32, height: 32, bgcolor: 'primary.main'}}>
                  {user?.firstName?.[0] || user?.username?.[0] || 'U'}
                  </Avatar>
              )}
                          <Typography variant="body2" fontWeight={600}>
                {profile?.displayName || user?.firstName || user?.username || 'User'}
                          </Typography>
                      </Button>

                      <Button variant="contained" color="error" onClick={logout}>
              Logout
                      </Button>
                  </Toolbar>
              </AppBar>

              <Box component="main" sx={{flexGrow: 1, p: 3, overflow: 'auto', bgcolor: 'background.default'}}>
                  {currentView === 'library' && <LibraryPage onGameSelect={handleGameSelect}/>}
                  {currentView === 'store' && <StorePage/>}
          {currentView === 'games' && <GameCatalog onGameSelect={handleGameSelect} />}
          {currentView === 'lobby' && selectedGameId && (
            <LobbyPage gameId={selectedGameId} onBack={handleBackToGames} />
          )}
          {currentView === 'register' && isAdmin() && <GameRegistrationForm />}
                  {currentView === 'friends' && <FriendsPage/>}
          {currentView === 'chat' && <ChatPage />}
          {currentView === 'profile' && <ProfileView />}
              </Box>
          </Box>
      </Box>
  );
}

export default App;

