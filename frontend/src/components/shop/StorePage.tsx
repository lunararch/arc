import {useEffect, useState} from 'react';
import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    CardMedia,
    Chip,
    CircularProgress,
    Grid,
    Skeleton,
    Snackbar,
    Typography,
} from '@mui/material';
import {CheckCircle, Cloud, CloudOff, ShoppingCart, People} from '@mui/icons-material';
import { GameRulesButton } from '../gameCatalog/GameRulesButton';
import {useCreateCheckout, useShopGames, useVerifySession} from '../../hooks';
import type {ShopGame} from '../../types/shop';
import {GameFilter, useGameFilter, filterAndSortGames} from '../common';
import type {SortOption} from '../common';
import {alpha} from '@mui/material/styles';

interface ShopGameCardProps {
    game: ShopGame;
    onPurchase: (gameId: string) => void;
    isPurchasing: boolean;
}

const ShopGameCard = ({game, onPurchase, isPurchasing}: ShopGameCardProps) => {
    const formatPrice = (price: number, currency: string) => {
        return new Intl.NumberFormat('en-EU', {
            style: 'currency',
            currency: currency || 'EUR',
        }).format(price);
    };

    return (
        <Card
            sx={{
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(192, 132, 252, 0.2)',
                borderRadius: 4,
                overflow: 'hidden',
                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                '&:hover': {
                    transform: 'translateY(-6px)',
                    borderColor: 'rgba(192, 132, 252, 0.4)',
                    boxShadow: '0 20px 40px rgba(192, 132, 252, 0.15), 0 0 30px rgba(192, 132, 252, 0.1)',
                },
            }}
        >
            <CardMedia
                component="div"
                sx={{
                    height: 180,
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.15) 0%, rgba(255, 135, 192, 0.1) 100%)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    position: 'relative',
                }}
            >
                {game.iconUrl ? (
                    <Box
                        component="img"
                        src={game.iconUrl}
                        alt={game.name}
                        sx={{
                            maxWidth: '100%',
                            maxHeight: '100%',
                            objectFit: 'cover',
                        }}
                    />
                ) : (
                    <Typography variant="h2" sx={{opacity: 0.3}}>
                        🎮
                    </Typography>
                )}
                <Chip
                    icon={game.isOnline ? <Cloud/> : <CloudOff/>}
                    label={game.isOnline ? 'Online' : 'Offline'}
                    size="small"
                    color={game.isOnline ? 'success' : 'default'}
                    sx={{
                        position: 'absolute',
                        top: 8,
                        right: 8,
                        backdropFilter: 'blur(8px)',
                        fontWeight: 600,
                    }}
                />
                {game.isOnline && game.currentPlayersCount !== undefined && (
                    <Box
                        sx={{
                            position: 'absolute',
                            top: 44,
                            right: 8,
                            display: 'flex',
                            alignItems: 'center',
                            gap: 0.5,
                            backgroundColor: alpha('#000', 0.7),
                            backdropFilter: 'blur(8px)',
                            borderRadius: 1,
                            px: 1,
                            py: 0.5,
                        }}
                    >
                        <People sx={{ fontSize: 16, color: 'white' }} />
                        <Typography
                            variant="caption"
                            sx={{
                                color: 'white',
                                fontWeight: 600,
                            }}
                        >
                            {game.currentPlayersCount}
                        </Typography>
                    </Box>
                )}
            </CardMedia>
            <CardContent sx={{flexGrow: 1, display: 'flex', flexDirection: 'column'}}>
                <Typography variant="h6" component="h3" gutterBottom noWrap sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}>
                    <Box sx={{overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', pr: 1}}>{game.name}</Box>
                    <GameRulesButton gameId={game.gameId} gameName={game.name} />
                </Typography>
                <Typography
                    variant="body2"
                    color="text.secondary"
                    sx={{
                        flexGrow: 1,
                        overflow: 'hidden',
                        textOverflow: 'ellipsis',
                        display: '-webkit-box',
                        WebkitLineClamp: 2,
                        WebkitBoxOrient: 'vertical',
                        mb: 2,
                    }}
                >
                    {game.description || 'No description available'}
                </Typography>
                <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
                    <Typography 
                        variant="h6" 
                        fontWeight="bold"
                        sx={{
                            background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                            backgroundClip: 'text',
                            WebkitBackgroundClip: 'text',
                            WebkitTextFillColor: 'transparent',
                        }}
                    >
                        {formatPrice(game.price, game.currency)}
                    </Typography>
                    {game.isOwned ? (
                        <Chip
                            icon={<CheckCircle/>}
                            label="Owned"
                            color="success"
                            variant="outlined"
                            sx={{
                                borderColor: 'rgba(16, 185, 129, 0.5)',
                                fontWeight: 600,
                            }}
                        />
                    ) : (
                        <Button
                            variant="contained"
                            startIcon={isPurchasing ? <CircularProgress size={20} color="inherit"/> : <ShoppingCart/>}
                            onClick={() => onPurchase(game.gameId)}
                            disabled={isPurchasing}
                            sx={{
                                background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                                '&:hover': {
                                    background: 'linear-gradient(135deg, #9333EA 0%, #7C3AED 100%)',
                                },
                            }}
                        >
                            {isPurchasing ? 'Processing...' : 'Buy Now'}
                        </Button>
                    )}
                </Box>
                
            </CardContent>
        </Card>
    );
};

const ShopGameCardSkeleton = () => (
    <Card sx={{
        height: '100%',
        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
        backdropFilter: 'blur(12px)',
        border: '1px solid rgba(192, 132, 252, 0.2)',
        borderRadius: 4,
    }}>
        <Skeleton variant="rectangular" height={180} sx={{ bgcolor: 'rgba(192, 132, 252, 0.1)' }}/>
        <CardContent>
            <Skeleton variant="text" width="60%" height={32} sx={{ bgcolor: 'rgba(192, 132, 252, 0.1)' }}/>
            <Skeleton variant="text" width="100%" sx={{ bgcolor: 'rgba(192, 132, 252, 0.1)' }}/>
            <Skeleton variant="text" width="80%" sx={{ bgcolor: 'rgba(192, 132, 252, 0.1)' }}/>
            <Box sx={{display: 'flex', justifyContent: 'space-between', mt: 2}}>
                <Skeleton variant="text" width={60} height={32} sx={{ bgcolor: 'rgba(192, 132, 252, 0.1)' }}/>
                <Skeleton variant="rectangular" width={100} height={36} sx={{borderRadius: 1, bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
            </Box>
        </CardContent>
    </Card>
);

export const StorePage = () => {
    const {data: games, isLoading, error, refetch} = useShopGames();
    const createCheckout = useCreateCheckout();
    const verifySession = useVerifySession();
    const [successMessage, setSuccessMessage] = useState<string | null>(null);
    const [errorMessage, setErrorMessage] = useState<string | null>(null);
    const [filterState, filterHandlers] = useGameFilter('name');

    useEffect(() => {
        const urlParams = new URLSearchParams(window.location.search);
        const success = urlParams.get('success');
        const canceled = urlParams.get('canceled');
        const sessionId = urlParams.get('session_id');

        if (success === 'true' && sessionId) {
            verifySession.mutate(sessionId, {
                onSuccess: (data) => {
                    if (data.success) {
                        setSuccessMessage('🎉 Purchase successful! The game has been added to your library.');
                        refetch();
                    }
                },
            });
            window.history.replaceState({}, '', window.location.pathname);
        } else if (canceled === 'true') {
            setErrorMessage('Purchase was canceled.');
            window.history.replaceState({}, '', window.location.pathname);
        }
    }, []);

    const handlePurchase = (gameId: string) => {
        createCheckout.mutate(gameId, {
            onError: (error: Error) => {
                setErrorMessage(error.message || 'Failed to start checkout');
            },
        });
    };

    if (isLoading) {
        return (
            <Box>
                <Typography variant="h2" gutterBottom>
                    🛒 Game Store
                </Typography>
                <Typography variant="body1" color="text.secondary" sx={{mb: 4}}>
                    Browse and purchase games to add to your library
                </Typography>
                <Grid container spacing={3}>
                    {[1, 2, 3, 4, 5, 6].map((i) => (
                        <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={i}>
                            <ShopGameCardSkeleton/>
                        </Grid>
                    ))}
                </Grid>
            </Box>
        );
    }

    if (error) {
        return (
            <Box>
                <Typography variant="h2" gutterBottom>
                    🛒 Game Store
                </Typography>
                <Alert severity="error" sx={{mt: 2}}>
                    Failed to load store: {error.message}
                </Alert>
                <Button variant="contained" onClick={() => refetch()} sx={{mt: 2}}>
                    Try Again
                </Button>
            </Box>
        );
    }

    const availableGames = games?.filter(g => !g.isOwned) || [];
    const ownedGames = games?.filter(g => g.isOwned) || [];

    const customSort = (a: ShopGame, b: ShopGame, sortBy: SortOption) => {
        switch (sortBy) {
            case 'price':
                return a.price - b.price;
            case 'players':
                return (a.currentPlayersCount || 0) - (b.currentPlayersCount || 0);
            case 'name':
            default:
                return a.name.localeCompare(b.name);
        }
    };

    const filteredAvailableGames = filterAndSortGames(availableGames, filterState, customSort);
    const filteredOwnedGames = filterAndSortGames(ownedGames, filterState, customSort);

    return (
        <Box>
            <Box sx={{
                display: 'flex', 
                justifyContent: 'space-between', 
                alignItems: 'center', 
                mb: 4,
                pb: 3,
                borderBottom: '1px solid rgba(192, 132, 252, 0.15)',
            }}>
                <Box>
                    <Typography 
                        variant="h2" 
                        sx={{
                            background: 'linear-gradient(135deg, #FF87C0 0%, #C084FC 100%)',
                            backgroundClip: 'text',
                            WebkitBackgroundClip: 'text',
                            WebkitTextFillColor: 'transparent',
                            fontWeight: 700,
                        }}
                    >
                        🛒 Game Store
                    </Typography>
                    <Typography variant="body1" color="text.secondary" sx={{mt: 1}}>
                        Browse and purchase games to add to your library
                    </Typography>
                </Box>
            </Box>

            <Box sx={{
                background: 'linear-gradient(135deg, rgba(255, 135, 192, 0.06) 0%, rgba(192, 132, 252, 0.04) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(255, 135, 192, 0.15)',
                borderRadius: 3,
                p: 2.5,
                mb: 4,
            }}>
                <GameFilter
                    searchTerm={filterState.searchTerm}
                    sortBy={filterState.sortBy}
                    sortOrder={filterState.sortOrder}
                    onSearchChange={filterHandlers.setSearchTerm}
                    onSortByChange={filterHandlers.setSortBy}
                    onSortOrderToggle={filterHandlers.toggleSortOrder}
                    showPriceSort={true}
                    showPlayerSort={true}
                    resultCount={filteredAvailableGames.length + filteredOwnedGames.length}
                />
            </Box>

            {availableGames.length === 0 && ownedGames.length === 0 && (
                <Box sx={{
                    textAlign: 'center', 
                    py: 10,
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                    backdropFilter: 'blur(8px)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
                    borderRadius: 3,
                }}>
                    <Typography variant="h4" sx={{ mb: 2, opacity: 0.8 }}>🎮</Typography>
                    <Typography variant="h5" color="text.secondary" gutterBottom>
                        No games available yet
                    </Typography>
                    <Typography color="text.disabled">
                        Games will appear here once they are registered with the platform
                    </Typography>
                </Box>
            )}

            {filteredAvailableGames.length > 0 && (
                <>
                    <Typography 
                        variant="h5" 
                        sx={{
                            mt: 2, 
                            mb: 3,
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                        }}
                    >
                        <Box 
                            component="span"
                            sx={{
                                width: 8,
                                height: 24,
                                borderRadius: 1,
                                background: 'linear-gradient(180deg, #C084FC 0%, #FF87C0 100%)',
                            }}
                        />
                        Available for Purchase ({filteredAvailableGames.length})
                    </Typography>
                    <Grid container spacing={3}>
                        {filteredAvailableGames.map((game) => (
                            <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={game.gameId}>
                                <ShopGameCard
                                    game={game}
                                    onPurchase={handlePurchase}
                                    isPurchasing={createCheckout.isPending}
                                />
                            </Grid>
                        ))}
                    </Grid>
                </>
            )}

            {filteredOwnedGames.length > 0 && (
                <>
                    <Typography 
                        variant="h5" 
                        sx={{
                            mt: 6, 
                            mb: 3,
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                        }}
                    >
                        <Box 
                            component="span"
                            sx={{
                                width: 8,
                                height: 24,
                                borderRadius: 1,
                                background: 'linear-gradient(180deg, #10B981 0%, #059669 100%)',
                            }}
                        />
                        Already Owned ({filteredOwnedGames.length})
                    </Typography>
                    <Grid container spacing={3}>
                        {filteredOwnedGames.map((game) => (
                            <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={game.gameId}>
                                <ShopGameCard
                                    game={game}
                                    onPurchase={handlePurchase}
                                    isPurchasing={false}
                                />
                            </Grid>
                        ))}
                    </Grid>
                </>
            )}

            {filteredAvailableGames.length === 0 && availableGames.length > 0 && (
                <Box sx={{
                    textAlign: 'center', 
                    py: 6,
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                    backdropFilter: 'blur(8px)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
                    borderRadius: 3,
                }}>
                    <Typography variant="h6" color="text.secondary">
                        No games found matching "{filterState.searchTerm}"
                    </Typography>
                    <Typography variant="body2" color="text.disabled">
                        Try adjusting your search or filters
                    </Typography>
                </Box>
            )}

            <Snackbar
                open={!!successMessage}
                autoHideDuration={6000}
                onClose={() => setSuccessMessage(null)}
                anchorOrigin={{vertical: 'bottom', horizontal: 'center'}}
            >
                <Alert severity="success" onClose={() => setSuccessMessage(null)}>
                    {successMessage}
                </Alert>
            </Snackbar>

            <Snackbar
                open={!!errorMessage}
                autoHideDuration={6000}
                onClose={() => setErrorMessage(null)}
                anchorOrigin={{vertical: 'bottom', horizontal: 'center'}}
            >
                <Alert severity="error" onClose={() => setErrorMessage(null)}>
                    {errorMessage}
                </Alert>
            </Snackbar>
        </Box>
    );
};

export default StorePage;
