import {useEffect, useState} from 'react';
import {Navigate, Route, Routes, useNavigate, useParams} from 'react-router-dom';
import {AppBar, Box, Button, Card, CardContent, Chip, Menu, MenuItem, Toolbar, Typography,} from '@mui/material';
import {
    AddCircleOutline,
    Chat,
    EmojiEvents,
    Gamepad,
    History,
    Inventory,
    People,
    ShoppingBag,
    Store,
} from '@mui/icons-material';
import {useAuth} from './context/AuthContext';
import {GameCatalog} from './components/gameCatalog/GameCatalog';
import {GameRegistrationForm} from './components/admin/GameRegistrationForm';
import {NotificationBell, NotificationDropdown, NotificationPopupContainer} from './components/notifications';
import {ProfileView, PublicProfileView} from './components/profile';
import {FriendsPage} from './components/friends';
import {LibraryPage, StorePage} from './components/shop';
import {
    AchievementStorePage,
    MyInventoryPage,
    TransactionHistoryPage,
    WalletDisplay
} from './components/achievementStore';
import {AvatarWithFrame} from './components/common/AvatarWithFrame';
import LobbyPage from './pages/Lobby';
import LobbyDetail from './components/lobby/LobbyDetail';
import ChatPage from './pages/ChatPage';
import {useFriendNotifications, useProfile} from './hooks';
import {GameHost, Overlay} from './components/overlay';
import {useOverlay} from './context/OverlayContext';
import {useActiveGame} from './context/ActiveGameContext';
import {ThemeSwitcher} from './components/common/ThemeSwitcher';
import {AIChatbot} from './components/aiChatbot';

function LobbyDetailRoute() {
    const {gameId, lobbyId} = useParams<{ gameId: string; lobbyId: string }>();
    const navigate = useNavigate();

    if (!lobbyId) {
        return <Navigate to="/library" replace/>;
    }

    return (
        <LobbyDetail
            lobbyId={lobbyId}
            onBack={() => navigate(gameId ? `/lobby/${gameId}` : '/library')}
        />
    );
}

function LobbyPageRoute() {
    const {gameId} = useParams<{ gameId: string }>();
    const navigate = useNavigate();

    if (!gameId) {
        return <Navigate to="/library" replace/>;
    }

    return (
        <LobbyPage
            gameId={gameId}
            onBack={() => navigate('/library')}
        />
    );
}

function PublicProfileRoute() {
    const {profileId} = useParams<{ profileId: string }>();
    const navigate = useNavigate();

    if (!profileId) {
        return <Navigate to="/profile" replace/>;
    }

    return (
        <PublicProfileView
            profileId={profileId}
            onBack={() => navigate('/profile')}
        />
    );
}

function App() {
    const {authenticated, user, login, logout, isAdmin} = useAuth();
    const {openOverlay} = useOverlay();
    const {activeGame, isGameActive, exitGame} = useActiveGame();
    const {data: profile} = useProfile();
    const navigate = useNavigate();
    
    useFriendNotifications();

    const [anchorLegacy, setAnchorLegacy] = useState<null | HTMLElement>(null);
    const [anchorBrowse, setAnchorBrowse] = useState<null | HTMLElement>(null);
    const [anchorRewards, setAnchorRewards] = useState<null | HTMLElement>(null);
    const [anchorSocial, setAnchorSocial] = useState<null | HTMLElement>(null);

    useEffect(() => {
        const handler = (e: Event) => {
            const detail = (e as CustomEvent).detail as string | undefined;
            if (!detail) return;

            const routeMap: Record<string, string> = {
                'games': '/games',
                'register': '/register',
                'store': '/store',
                'library': '/library',
                'friends': '/friends',
                'lobby': '/library',
                'profile': '/profile',
                'chat': '/chat',
                'achievement-store': '/achievement-store',
                'my-inventory': '/my-inventory',
                'transactions': '/transactions',
            };

            const route = routeMap[detail];
            if (route) {
                navigate(route);
            }
        };

        const viewProfileHandler = (e: Event) => {
            const profileId = (e as CustomEvent).detail as string | undefined;
            if (profileId) {
                navigate(`/profile/${profileId}`);
            }
        };

        window.addEventListener('navigate', handler as EventListener);
        window.addEventListener('viewProfile', viewProfileHandler as EventListener);

        return () => {
            window.removeEventListener('navigate', handler as EventListener);
            window.removeEventListener('viewProfile', viewProfileHandler as EventListener);
        };
    }, [navigate]);

    const handleGameSelect = (gameId: string) => {
        navigate(`/lobby/${gameId}`);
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

    return (
        <Box sx={{display: 'flex', minHeight: '100vh', bgcolor: 'background.default'}}>
            <Overlay/>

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
                        <Box sx={{display: 'flex', gap: 1, alignItems: 'center'}}>
                            <Button
                                onClick={(e) => setAnchorLegacy(e.currentTarget)}
                                startIcon={<Gamepad/>}
                                sx={{textTransform: 'none'}}
                            >
                                Legacy
                            </Button>
                            <Menu
                                anchorEl={anchorLegacy}
                                open={Boolean(anchorLegacy)}
                                onClose={() => setAnchorLegacy(null)}
                            >
                                <MenuItem onClick={() => {
                                    navigate('/games');
                                    setAnchorLegacy(null);
                                }}>
                                    <Gamepad sx={{mr: 1}}/> Game Catalog
                                </MenuItem>
                                {isAdmin() && (
                                    <MenuItem onClick={() => {
                                        navigate('/register');
                                        setAnchorLegacy(null);
                                    }}>
                                        <AddCircleOutline sx={{mr: 1}}/> Register Game
                                    </MenuItem>
                                )}
                            </Menu>

                            <Button
                                onClick={(e) => setAnchorBrowse(e.currentTarget)}
                                startIcon={<Store/>}
                                sx={{textTransform: 'none'}}
                            >
                                Browse
                            </Button>
                            <Menu
                                anchorEl={anchorBrowse}
                                open={Boolean(anchorBrowse)}
                                onClose={() => setAnchorBrowse(null)}
                            >
                                <MenuItem onClick={() => {
                                    navigate('/library');
                                    setAnchorBrowse(null);
                                }}>
                                    <Inventory sx={{mr: 1}}/> My Library
                                </MenuItem>
                                <MenuItem onClick={() => {
                                    navigate('/store');
                                    setAnchorBrowse(null);
                                }}>
                                    <Store sx={{mr: 1}}/> Store
                                </MenuItem>
                            </Menu>

                            <Button
                                onClick={(e) => setAnchorRewards(e.currentTarget)}
                                startIcon={<EmojiEvents/>}
                                sx={{textTransform: 'none'}}
                            >
                                Rewards
                            </Button>
                            <Menu
                                anchorEl={anchorRewards}
                                open={Boolean(anchorRewards)}
                                onClose={() => setAnchorRewards(null)}
                            >
                                <MenuItem onClick={() => {
                                    navigate('/achievement-store');
                                    setAnchorRewards(null);
                                }}>
                                    <EmojiEvents sx={{mr: 1}}/> Achievement Store
                                </MenuItem>
                                <MenuItem onClick={() => {
                                    navigate('/my-inventory');
                                    setAnchorRewards(null);
                                }}>
                                    <ShoppingBag sx={{mr: 1}}/> My Inventory
                                </MenuItem>
                                <MenuItem onClick={() => {
                                    navigate('/transactions');
                                    setAnchorRewards(null);
                                }}>
                                    <History sx={{mr: 1}}/> Transactions
                                </MenuItem>
                            </Menu>

                            <Button
                                onClick={(e) => setAnchorSocial(e.currentTarget)}
                                startIcon={<People/>}
                                sx={{textTransform: 'none'}}
                            >
                                Social
                            </Button>
                            <Menu
                                anchorEl={anchorSocial}
                                open={Boolean(anchorSocial)}
                                onClose={() => setAnchorSocial(null)}
                            >
                                <MenuItem onClick={() => {
                                    navigate('/friends');
                                    setAnchorSocial(null);
                                }}>
                                    <People sx={{mr: 1}}/> Friends
                                </MenuItem>
                                <MenuItem onClick={() => {
                                    navigate('/chat');
                                    setAnchorSocial(null);
                                }}>
                                    <Chat sx={{mr: 1}}/> Chat
                                </MenuItem>
                            </Menu>
                        </Box>

                        <Box sx={{flexGrow: 1}}/>

                        <WalletDisplay/>

                        <Box sx={{position: 'relative'}}>
                            <NotificationBell/>
                            <NotificationDropdown/>
                        </Box>

                        <Chip
                            label="⌨️ Shift+Tab"
                            onClick={openOverlay}
                            sx={{cursor: 'pointer'}}
                            variant="outlined"
                        />

                        <ThemeSwitcher/>

                        <Button
                            onClick={() => navigate('/profile')}
                            sx={{
                                textTransform: 'none',
                                color: 'text.primary',
                                gap: 1,
                            }}
                        >
                            {profile?.avatarUrl ? (
                                <AvatarWithFrame src={profile.avatarUrl} size={32}/>
                            ) : (
                                <AvatarWithFrame size={32} sx={{bgcolor: 'primary.main'}}>
                                    {user?.firstName?.[0] || user?.username?.[0] || 'U'}
                                </AvatarWithFrame>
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
                    <Routes>
                        <Route path="/library" element={<LibraryPage onGameSelect={handleGameSelect}/>}/>
                        <Route path="/store" element={<StorePage/>}/>
                        <Route path="/games" element={<GameCatalog onGameSelect={handleGameSelect}/>}/>
                        <Route path="/lobby/:gameId/:lobbyId" element={<LobbyDetailRoute/>}/>
                        <Route path="/lobby/:gameId" element={<LobbyPageRoute/>}/>
                        {isAdmin() && <Route path="/register" element={<GameRegistrationForm/>}/>}
                        <Route path="/friends" element={<FriendsPage/>}/>
                        <Route path="/chat" element={<ChatPage/>}/>
                        <Route path="/profile/:profileId" element={<PublicProfileRoute/>}/>
                        <Route path="/profile" element={<ProfileView/>}/>
                        <Route path="/achievement-store" element={<AchievementStorePage/>}/>
                        <Route path="/my-inventory" element={<MyInventoryPage/>}/>
                        <Route path="/transactions" element={<TransactionHistoryPage/>}/>
                        <Route path="*" element={<Navigate to="/library" replace/>}/>
                    </Routes>
                </Box>
            </Box>

            <AIChatbot/>
            <NotificationPopupContainer/>
        </Box>
    );
}

export default App;

