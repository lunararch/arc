import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    CardMedia,
    Chip,
    Grid,
    IconButton,
    Skeleton,
    Tooltip,
    Typography
} from '@mui/material';
import {Cloud, CloudOff, Inventory, PlayArrow, Star, StarBorder, People} from '@mui/icons-material';
import {GameRulesButton} from '../gameCatalog/GameRulesButton';
import {useLibrary, useMyFavoriteIds, useToggleFavorite} from '../../hooks';
import type {LibraryGame} from '../../types/shop';
import React from "react";
import {GameFilter, useGameFilter, filterAndSortGames} from '../common';
import type {SortOption} from '../common';
import {alpha} from '@mui/material/styles';

interface LibraryGameCardProps {
    game: LibraryGame;
    onPlay: (gameId: string) => void;
    isFavorite: boolean;
    onToggleFavorite: (gameId: string, isFavorite: boolean) => void;
    isTogglingFavorite: boolean;
}

const LibraryGameCard = ({game, onPlay, isFavorite, onToggleFavorite, isTogglingFavorite}: LibraryGameCardProps) => {
    const handleFavoriteClick = (e: React.MouseEvent) => {
        e.stopPropagation();
        onToggleFavorite(game.gameId, isFavorite);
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
                <Box sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between', mb: 1}}>
                    <Typography variant="h6" component="h3" noWrap sx={{
                        overflow: 'hidden',
                        textOverflow: 'ellipsis',
                        whiteSpace: 'nowrap',
                        pr: 1,
                        flex: 1
                    }}>
                        {game.name}
                    </Typography>
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
                        <Tooltip title={isFavorite ? 'Remove from favorites' : 'Add to favorites (max 10)'}>
                            <IconButton
                                size="small"
                                onClick={handleFavoriteClick}
                                disabled={isTogglingFavorite}
                                sx={{
                                    color: isFavorite ? 'warning.main' : 'action.disabled',
                                    '&:hover': {
                                        color: isFavorite ? 'warning.dark' : 'warning.light',
                                    },
                                }}
                            >
                                {isFavorite ? <Star/> : <StarBorder/>}
                            </IconButton>
                        </Tooltip>
                        <GameRulesButton gameId={game.gameId} gameName={game.name}/>
                    </Box>
                </Box>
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
                    sx={{
                        background: game.isOnline 
                            ? 'linear-gradient(135deg, #10B981 0%, #059669 100%)'
                            : undefined,
                        boxShadow: game.isOnline ? '0 4px 15px rgba(16, 185, 129, 0.3)' : undefined,
                        '&:hover': {
                            background: game.isOnline 
                                ? 'linear-gradient(135deg, #059669 0%, #047857 100%)'
                                : undefined,
                        },
                    }}
                >
                    {game.isOnline ? 'Play Now' : 'Game Offline'}
                </Button>
                
            </CardContent>
        </Card>
    );
};

const LibraryGameCardSkeleton = () => (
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
            <Skeleton variant="rectangular" width="100%" height={36} sx={{mt: 2, borderRadius: 1, bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
        </CardContent>
    </Card>
);

interface LibraryPageProps {
    onGameSelect: (gameId: string) => void;
}

export const LibraryPage = ({onGameSelect}: LibraryPageProps) => {
    const {data: games, isLoading, error, refetch} = useLibrary();
    const {data: favoriteIds = new Set<string>()} = useMyFavoriteIds();
    const {toggle: toggleFavorite, isLoading: isTogglingFavorite} = useToggleFavorite();
    const [filterState, filterHandlers] = useGameFilter('name');

    const handleToggleFavorite = async (gameId: string, isFavorite: boolean) => {
        try {
            await toggleFavorite(gameId, isFavorite);
        } catch (error) {
            console.error('Failed to toggle favorite:', error);
        }
    };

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

    const customSort = (a: LibraryGame, b: LibraryGame, sortBy: SortOption) => {
        switch (sortBy) {
            case 'date':
                if (!a.purchasedAt || !b.purchasedAt) return 0;
                return new Date(a.purchasedAt).getTime() - new Date(b.purchasedAt).getTime();
            case 'players':
                return (a.currentPlayersCount || 0) - (b.currentPlayersCount || 0);
            case 'name':
            default:
                return a.name.localeCompare(b.name);
        }
    };

    const filteredGames = filterAndSortGames(games || [], filterState, customSort);

    return (
        <Box>
            <Box sx={{
                display: 'flex', 
                alignItems: 'center', 
                gap: 2, 
                mb: 4,
                pb: 3,
                borderBottom: '1px solid rgba(192, 132, 252, 0.15)',
            }}>
                <Box sx={{
                    width: 50,
                    height: 50,
                    borderRadius: 2,
                    background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    boxShadow: '0 8px 25px rgba(192, 132, 252, 0.3)',
                }}>
                    <Inventory sx={{fontSize: 28, color: 'white'}}/>
                </Box>
                <Box>
                    <Typography 
                        variant="h2"
                        sx={{
                            background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                            backgroundClip: 'text',
                            WebkitBackgroundClip: 'text',
                            WebkitTextFillColor: 'transparent',
                            fontWeight: 700,
                        }}
                    >
                        My Library
                    </Typography>
                    <Typography variant="body1" color="text.secondary">
                        Your purchased games • {games?.length || 0} game{(games?.length || 0) !== 1 ? 's' : ''}
                    </Typography>
                </Box>
            </Box>

            {games && games.length > 0 && (
                <Box sx={{
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.06) 0%, rgba(255, 135, 192, 0.04) 100%)',
                    backdropFilter: 'blur(12px)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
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
                        showPlayerSort={true}
                        showDateSort={true}
                        resultCount={filteredGames.length}
                    />
                </Box>
            )}

            {(!games || games.length === 0) ? (
                <Box sx={{
                    textAlign: 'center', 
                    py: 10,
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                    backdropFilter: 'blur(8px)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
                    borderRadius: 3,
                }}>
                    <Typography variant="h3" sx={{mb: 2, opacity: 0.6}}>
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
                        sx={{
                            background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                            px: 4,
                        }}
                    >
                        Browse Store
                    </Button>
                </Box>
            ) : (
                <>
                    {filteredGames.length === 0 ? (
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
                    ) : (
                        <Grid container spacing={3}>
                            {filteredGames.map((game) => (
                                <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={game.gameId}>
                                    <LibraryGameCard
                                        game={game}
                                        onPlay={handlePlay}
                                        isFavorite={favoriteIds.has(game.gameId)}
                                        onToggleFavorite={handleToggleFavorite}
                                        isTogglingFavorite={isTogglingFavorite}
                                    />
                                </Grid>
                            ))}
                        </Grid>
                    )}
                </>
            )}
        </Box>
    );
};

export default LibraryPage;
