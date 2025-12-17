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
import {CheckCircle, Cloud, CloudOff, ShoppingCart,} from '@mui/icons-material';
import { GameRulesButton } from '../gameCatalog/GameRulesButton';
import {useCreateCheckout, useShopGames, useVerifySession} from '../../hooks';
import type {ShopGame} from '../../types/shop';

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
                transition: 'transform 0.2s, box-shadow 0.2s',
                '&:hover': {
                    transform: 'translateY(-4px)',
                    boxShadow: 6,
                },
            }}
        >
            <CardMedia
                component="div"
                sx={{
                    height: 180,
                    bgcolor: 'grey.800',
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
                    }}
                />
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
                    <Typography variant="h6" color="primary" fontWeight="bold">
                        {formatPrice(game.price, game.currency)}
                    </Typography>
                    {game.isOwned ? (
                        <Chip
                            icon={<CheckCircle/>}
                            label="Owned"
                            color="success"
                            variant="outlined"
                        />
                    ) : (
                        <Button
                            variant="contained"
                            startIcon={isPurchasing ? <CircularProgress size={20} color="inherit"/> : <ShoppingCart/>}
                            onClick={() => onPurchase(game.gameId)}
                            disabled={isPurchasing}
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
    <Card sx={{height: '100%'}}>
        <Skeleton variant="rectangular" height={180}/>
        <CardContent>
            <Skeleton variant="text" width="60%" height={32}/>
            <Skeleton variant="text" width="100%"/>
            <Skeleton variant="text" width="80%"/>
            <Box sx={{display: 'flex', justifyContent: 'space-between', mt: 2}}>
                <Skeleton variant="text" width={60} height={32}/>
                <Skeleton variant="rectangular" width={100} height={36} sx={{borderRadius: 1}}/>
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

    return (
        <Box>
            <Typography variant="h2" gutterBottom>
                🛒 Game Store
            </Typography>
            <Typography variant="body1" color="text.secondary" sx={{mb: 4}}>
                Browse and purchase games to add to your library
            </Typography>

            {availableGames.length === 0 && ownedGames.length === 0 && (
                <Card sx={{textAlign: 'center', py: 8}}>
                    <CardContent>
                        <Typography variant="h5" color="text.secondary" gutterBottom>
                            🎮 No games available yet
                        </Typography>
                        <Typography color="text.disabled">
                            Games will appear here once they are registered with the platform
                        </Typography>
                    </CardContent>
                </Card>
            )}

            {availableGames.length > 0 && (
                <>
                    <Typography variant="h5" gutterBottom sx={{mt: 2}}>
                        Available for Purchase ({availableGames.length})
                    </Typography>
                    <Grid container spacing={3}>
                        {availableGames.map((game) => (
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

            {ownedGames.length > 0 && (
                <>
                    <Typography variant="h5" gutterBottom sx={{mt: 6}}>
                        Already Owned ({ownedGames.length})
                    </Typography>
                    <Grid container spacing={3}>
                        {ownedGames.map((game) => (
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
