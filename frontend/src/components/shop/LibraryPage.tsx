import {Alert, Box, Button, Card, CardContent, CardMedia, Chip, Grid, Skeleton, Typography} from '@mui/material';
import {Cloud, CloudOff, Inventory, PlayArrow,} from '@mui/icons-material';
import { GameRulesButton } from '../gameCatalog/GameRulesButton';
import {useLibrary} from '../../hooks';
import type {LibraryGame} from '../../types/shop';

interface LibraryGameCardProps {
    game: LibraryGame;
    onPlay: (gameId: string) => void;
}

const LibraryGameCard = ({game, onPlay}: LibraryGameCardProps) => {
    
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
                {game.purchasedAt && (
                    <Typography variant="caption" color="text.disabled" sx={{mb: 1}}>
                        Purchased: {new Date(game.purchasedAt).toLocaleDateString()}
                    </Typography>
                )}
                <Button
                    variant="contained"
                    color="primary"
                    startIcon={<PlayArrow/>}
                    onClick={() => onPlay(game.gameId)}
                    disabled={!game.isOnline}
                    fullWidth
                >
                    {game.isOnline ? 'Play Now' : 'Game Offline'}
                </Button>
                
            </CardContent>
        </Card>
    );
};

const LibraryGameCardSkeleton = () => (
    <Card sx={{height: '100%'}}>
        <Skeleton variant="rectangular" height={180}/>
        <CardContent>
            <Skeleton variant="text" width="60%" height={32}/>
            <Skeleton variant="text" width="100%"/>
            <Skeleton variant="text" width="80%"/>
            <Skeleton variant="rectangular" width="100%" height={36} sx={{mt: 2, borderRadius: 1}}/>
        </CardContent>
    </Card>
);

interface LibraryPageProps {
    onGameSelect: (gameId: string) => void;
}

export const LibraryPage = ({onGameSelect}: LibraryPageProps) => {
    const {data: games, isLoading, error, refetch} = useLibrary();

    if (isLoading) {
        return (
            <Box>
                <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 2}}>
                    <Inventory sx={{fontSize: 40}}/>
                    <Typography variant="h2">My Library</Typography>
                </Box>
                <Typography variant="body1" color="text.secondary" sx={{mb: 4}}>
                    Your purchased games
                </Typography>
                <Grid container spacing={3}>
                    {[1, 2, 3, 4].map((i) => (
                        <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={i}>
                            <LibraryGameCardSkeleton/>
                        </Grid>
                    ))}
                </Grid>
            </Box>
        );
    }

    if (error) {
        return (
            <Box>
                <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 2}}>
                    <Inventory sx={{fontSize: 40}}/>
                    <Typography variant="h2">My Library</Typography>
                </Box>
                <Alert severity="error" sx={{mt: 2}}>
                    Failed to load library: {error.message}
                </Alert>
                <Button variant="contained" onClick={() => refetch()} sx={{mt: 2}}>
                    Try Again
                </Button>
            </Box>
        );
    }

    const handlePlay = (gameId: string) => {
        onGameSelect(gameId);
    };

    return (
        <Box>
            <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 2}}>
                <Inventory sx={{fontSize: 40}}/>
                <Typography variant="h2">My Library</Typography>
            </Box>
            <Typography variant="body1" color="text.secondary" sx={{mb: 4}}>
                Your purchased games • {games?.length || 0} game{(games?.length || 0) !== 1 ? 's' : ''}
            </Typography>

            {(!games || games.length === 0) ? (
                <Card sx={{textAlign: 'center', py: 8}}>
                    <CardContent>
                        <Typography variant="h1" sx={{mb: 2, opacity: 0.5}}>
                            📚
                        </Typography>
                        <Typography variant="h5" color="text.secondary" gutterBottom>
                            Your library is empty
                        </Typography>
                        <Typography color="text.disabled" sx={{mb: 3}}>
                            Purchase games from the Store to add them here
                        </Typography>
                        <Button
                            variant="contained"
                            onClick={() => {
                                window.dispatchEvent(new CustomEvent('navigate', {detail: 'store'}));
                            }}
                        >
                            Browse Store
                        </Button>
                    </CardContent>
                </Card>
            ) : (
                <Grid container spacing={3}>
                    {games.map((game) => (
                        <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={game.gameId}>
                            <LibraryGameCard game={game} onPlay={handlePlay}/>
                        </Grid>
                    ))}
                </Grid>
            )}
        </Box>
    );
};

export default LibraryPage;
