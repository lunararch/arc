import {Alert, Box, Button, Grid, Typography} from '@mui/material';
import {Inventory} from '@mui/icons-material';
import {GameRulesButton} from '../gameCatalog/GameRulesButton';
import {useLibrary, useMyFavoriteIds, useToggleFavorite} from '../../hooks';
import type {LibraryGame} from '../../types/shop';
import type {SortOption} from '../common';
import {filterAndSortGames, GameCardSkeleton, GameFilter, LibraryGameCard} from '../common';
import {useGameFilter} from "../../hooks/useGameFilters.ts";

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
                            <GameCardSkeleton/>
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
                                        rulesButton={<GameRulesButton gameId={game.gameId} gameName={game.name}/>}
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
