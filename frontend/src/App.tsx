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
    KeyboardArrowDown,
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
    const [anchorRewards, setAnchorRewards] = useState<null | HTMLElement>(null);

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
                    background: 'linear-gradient(135deg, #1a1225 0%, #2d1b3d 50%, #1a1225 100%)',
                    position: 'relative',
                    overflow: 'hidden',
                }}
            >
                <Box sx={{
                    position: 'absolute',
                    top: '10%',
                    left: '10%',
                    width: 300,
                    height: 300,
                    borderRadius: '50%',
                    background: 'radial-gradient(circle, rgba(192, 132, 252, 0.3) 0%, transparent 70%)',
                    filter: 'blur(60px)',
                    animation: 'pulse 4s ease-in-out infinite',
                }} />
                <Box sx={{
                    position: 'absolute',
                    bottom: '15%',
                    right: '15%',
                    width: 250,
                    height: 250,
                    borderRadius: '50%',
                    background: 'radial-gradient(circle, rgba(255, 135, 192, 0.3) 0%, transparent 70%)',
                    filter: 'blur(60px)',
                    animation: 'pulse 4s ease-in-out infinite 1s',
                }} />
                
                <Card sx={{
                    maxWidth: 450, 
                    width: '100%', 
                    textAlign: 'center',
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.1) 0%, rgba(255, 135, 192, 0.08) 100%)',
                    backdropFilter: 'blur(20px)',
                    border: '1px solid rgba(192, 132, 252, 0.3)',
                    borderRadius: 4,
                    boxShadow: '0 25px 50px -12px rgba(0, 0, 0, 0.5)',
                    position: 'relative',
                    zIndex: 1,
                }}>
                    <CardContent sx={{p: 5}}>
                        <Box sx={{
                            width: 80,
                            height: 80,
                            borderRadius: 3,
                            background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            mx: 'auto',
                            mb: 3,
                            boxShadow: '0 10px 40px rgba(192, 132, 252, 0.4)',
                        }}>
                            <Typography sx={{fontSize: '2.5rem'}}>🎮</Typography>
                        </Box>
                        <Typography 
                            variant="h3" 
                            sx={{
                                background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                backgroundClip: 'text',
                                WebkitBackgroundClip: 'text',
                                WebkitTextFillColor: 'transparent',
                                fontWeight: 800,
                                mb: 1,
                            }}
                        >
                            Arc Platform
                        </Typography>
                        <Typography variant="body1" color="text.secondary" sx={{mb: 4}}>
                            Your Ultimate Board Game Destination
                        </Typography>
                        <Button
                            variant="contained"
                            size="large"
                            fullWidth
                            onClick={login}
                            sx={{
                                py: 1.5,
                                fontSize: '1.1rem',
                                background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                                boxShadow: '0 8px 30px rgba(192, 132, 252, 0.4)',
                                '&:hover': {
                                    background: 'linear-gradient(135deg, #9333EA 0%, #7C3AED 100%)',
                                    boxShadow: '0 12px 40px rgba(192, 132, 252, 0.5)',
                                    transform: 'translateY(-2px)',
                                },
                            }}
                        >
                            🔐 Login with Keycloak
                        </Button>
                    </CardContent>
                </Card>
                <Box sx={{position: 'fixed', top: 16, right: 16, zIndex: 10}}>
                    <ThemeSwitcher/>
                </Box>
            </Box>
        );
    }

    return (
        <Box sx={{
            display: 'flex', 
            minHeight: '100vh', 
            background: (theme) => theme.palette.mode === 'dark' 
                ? 'linear-gradient(135deg, #1a1225 0%, #2d1b3d 50%, #1a1225 100%)'
                : theme.palette.background.default,
            backgroundAttachment: 'fixed',
        }}>
            <Overlay/>

            <Box sx={{flexGrow: 1, display: 'flex', flexDirection: 'column'}}>
                <AppBar
                    position="sticky"
                    color="default"
                    elevation={0}
                    sx={{
                        borderBottom: '1px solid',
                        borderColor: (theme) => theme.palette.mode === 'dark' 
                            ? 'rgba(192, 132, 252, 0.2)' 
                            : 'primary.main',
                        background: (theme) => theme.palette.mode === 'dark' 
                            ? 'linear-gradient(90deg, rgba(45, 30, 70, 0.85) 0%, rgba(35, 25, 60, 0.85) 100%)'
                            : 'linear-gradient(90deg, rgba(255, 248, 255, 0.98) 0%, rgba(237, 233, 254, 0.98) 100%)',
                        backdropFilter: 'blur(20px)',
                        boxShadow: (theme) => theme.palette.mode === 'dark'
                            ? '0 4px 30px rgba(0, 0, 0, 0.3)'
                            : '0 4px 15px rgba(0, 0, 0, 0.05)',
                    }}
                >
                    <Toolbar sx={{gap: 2, px: 3}}>
                        <Box sx={{display: 'flex', gap: 1, alignItems: 'center'}}>
                            <Button
                                onClick={(e) => setAnchorLegacy(e.currentTarget)}
                                startIcon={<Gamepad/>}
                                endIcon={<KeyboardArrowDown sx={{fontSize: 18}}/>}
                                sx={{
                                    textTransform: 'none',
                                    fontWeight: 600,
                                    px: 2,
                                    py: 1,
                                    borderRadius: 2,
                                    '&:hover': {
                                        bgcolor: 'action.hover',
                                        transform: 'translateY(-1px)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                Legacy
                            </Button>
                            <Menu
                                anchorEl={anchorLegacy}
                                open={Boolean(anchorLegacy)}
                                onClose={() => setAnchorLegacy(null)}
                                PaperProps={{
                                    sx: {
                                        mt: 1,
                                        borderRadius: 2,
                                        minWidth: 200,
                                        boxShadow: '0 4px 20px rgba(0,0,0,0.15)',
                                    }
                                }}
                            >
                                <MenuItem 
                                    onClick={() => {
                                        navigate('/games');
                                        setAnchorLegacy(null);
                                    }}
                                    sx={{
                                        py: 1.5,
                                        '&:hover': {bgcolor: 'primary.light', color: 'primary.dark'}
                                    }}
                                >
                                    <Gamepad sx={{mr: 1.5}}/> Game Catalog
                                </MenuItem>
                                {isAdmin() && (
                                    <MenuItem 
                                        onClick={() => {
                                            navigate('/register');
                                            setAnchorLegacy(null);
                                        }}
                                        sx={{
                                            py: 1.5,
                                            '&:hover': {bgcolor: 'primary.light', color: 'primary.dark'}
                                        }}
                                    >
                                        <AddCircleOutline sx={{mr: 1.5}}/> Register Game
                                    </MenuItem>
                                )}
                            </Menu>

                            <Button
                                onClick={() => navigate('/library')}
                                startIcon={<Inventory/>}
                                sx={{
                                    textTransform: 'none',
                                    fontWeight: 600,
                                    px: 2,
                                    py: 1,
                                    borderRadius: 2,
                                    bgcolor: window.location.pathname === '/library' ? 'primary.main' : 'transparent',
                                    color: window.location.pathname === '/library' ? 'primary.contrastText' : 'text.primary',
                                    '&:hover': {
                                        bgcolor: window.location.pathname === '/library' ? 'primary.dark' : 'action.hover',
                                        transform: 'translateY(-1px)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                Library
                            </Button>

                            <Button
                                onClick={() => navigate('/store')}
                                startIcon={<Store/>}
                                sx={{
                                    textTransform: 'none',
                                    fontWeight: 600,
                                    px: 2,
                                    py: 1,
                                    borderRadius: 2,
                                    bgcolor: window.location.pathname === '/store' ? 'secondary.main' : 'transparent',
                                    color: window.location.pathname === '/store' ? 'secondary.contrastText' : 'text.primary',
                                    '&:hover': {
                                        bgcolor: window.location.pathname === '/store' ? 'secondary.dark' : 'action.hover',
                                        transform: 'translateY(-1px)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                Store
                            </Button>

                            <Button
                                onClick={(e) => setAnchorRewards(e.currentTarget)}
                                startIcon={<EmojiEvents/>}
                                endIcon={<KeyboardArrowDown sx={{fontSize: 18}}/>}
                                sx={{
                                    textTransform: 'none',
                                    fontWeight: 600,
                                    px: 2,
                                    py: 1,
                                    borderRadius: 2,
                                    '&:hover': {
                                        bgcolor: 'action.hover',
                                        transform: 'translateY(-1px)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                Rewards
                            </Button>
                            <Menu
                                anchorEl={anchorRewards}
                                open={Boolean(anchorRewards)}
                                onClose={() => setAnchorRewards(null)}
                                PaperProps={{
                                    sx: {
                                        mt: 1,
                                        borderRadius: 2,
                                        minWidth: 200,
                                        boxShadow: '0 4px 20px rgba(0,0,0,0.15)',
                                    }
                                }}
                            >
                                <MenuItem 
                                    onClick={() => {
                                        navigate('/achievement-store');
                                        setAnchorRewards(null);
                                    }}
                                    sx={{
                                        py: 1.5,
                                        '&:hover': {bgcolor: 'warning.light', color: 'warning.dark'}
                                    }}
                                >
                                    <EmojiEvents sx={{mr: 1.5}}/> Achievement Store
                                </MenuItem>
                                <MenuItem 
                                    onClick={() => {
                                        navigate('/my-inventory');
                                        setAnchorRewards(null);
                                    }}
                                    sx={{
                                        py: 1.5,
                                        '&:hover': {bgcolor: 'warning.light', color: 'warning.dark'}
                                    }}
                                >
                                    <ShoppingBag sx={{mr: 1.5}}/> My Inventory
                                </MenuItem>
                                <MenuItem 
                                    onClick={() => {
                                        navigate('/transactions');
                                        setAnchorRewards(null);
                                    }}
                                    sx={{
                                        py: 1.5,
                                        '&:hover': {bgcolor: 'warning.light', color: 'warning.dark'}
                                    }}
                                >
                                    <History sx={{mr: 1.5}}/> Transactions
                                </MenuItem>
                            </Menu>

                            <Button
                                onClick={() => navigate('/friends')}
                                startIcon={<People/>}
                                sx={{
                                    textTransform: 'none',
                                    fontWeight: 600,
                                    px: 2,
                                    py: 1,
                                    borderRadius: 2,
                                    bgcolor: window.location.pathname === '/friends' ? 'info.main' : 'transparent',
                                    color: window.location.pathname === '/friends' ? 'info.contrastText' : 'text.primary',
                                    '&:hover': {
                                        bgcolor: window.location.pathname === '/friends' ? 'info.dark' : 'action.hover',
                                        transform: 'translateY(-1px)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                Friends
                            </Button>

                            <Button
                                onClick={() => navigate('/chat')}
                                startIcon={<Chat/>}
                                sx={{
                                    textTransform: 'none',
                                    fontWeight: 600,
                                    px: 2,
                                    py: 1,
                                    borderRadius: 2,
                                    bgcolor: window.location.pathname === '/chat' ? 'success.main' : 'transparent',
                                    color: window.location.pathname === '/chat' ? 'success.contrastText' : 'text.primary',
                                    '&:hover': {
                                        bgcolor: window.location.pathname === '/chat' ? 'success.dark' : 'action.hover',
                                        transform: 'translateY(-1px)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                Chat
                            </Button>
                        </Box>

                        <Box sx={{flexGrow: 1}}/>

                        <Box sx={{
                            bgcolor: 'rgba(255, 176, 32, 0.15)',
                            borderRadius: 2,
                            border: '1px solid',
                            borderColor: 'rgba(255, 176, 32, 0.3)',
                            px: 1,
                        }}>
                            <WalletDisplay/>
                        </Box>

                        <Box sx={{position: 'relative'}}>
                            <NotificationBell/>
                            <NotificationDropdown/>
                        </Box>

                        <Chip
                            label="⌨️ Shift+Tab"
                            onClick={openOverlay}
                            sx={{
                                cursor: 'pointer',
                                fontWeight: 600,
                                bgcolor: 'rgba(192, 132, 252, 0.15)',
                                borderColor: 'primary.main',
                                color: 'primary.light',
                                '&:hover': {
                                    bgcolor: 'rgba(192, 132, 252, 0.25)',
                                    borderColor: 'primary.light',
                                },
                                transition: 'all 0.2s ease',
                            }}
                            variant="outlined"
                        />

                        <ThemeSwitcher/>

                        <Button
                            onClick={() => navigate('/profile')}
                            sx={{
                                textTransform: 'none',
                                color: 'text.primary',
                                gap: 1,
                                px: 2,
                                py: 1,
                                borderRadius: 2,
                                border: '2px solid',
                                borderColor: window.location.pathname === '/profile' ? 'primary.main' : 'transparent',
                                bgcolor: window.location.pathname === '/profile' ? 'rgba(192, 132, 252, 0.2)' : 'transparent',
                                '&:hover': {
                                    bgcolor: 'rgba(192, 132, 252, 0.15)',
                                    borderColor: 'primary.main',
                                    transform: 'translateY(-1px)',
                                },
                                transition: 'all 0.2s ease',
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

                        <Button 
                            variant="contained" 
                            color="error" 
                            onClick={logout}
                            sx={{
                                fontWeight: 600,
                                px: 3,
                                borderRadius: 2,
                                '&:hover': {
                                    transform: 'translateY(-1px)',
                                    boxShadow: '0 4px 12px rgba(220, 53, 69, 0.4)',
                                },
                                transition: 'all 0.2s ease',
                            }}
                        >
                            Logout
                        </Button>
                    </Toolbar>
                </AppBar>

                <Box component="main" sx={{
                    flexGrow: 1, 
                    p: 3, 
                    overflow: 'auto', 
                    background: 'transparent',
                }}>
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

