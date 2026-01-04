import {
    Box,
    Button,
    CircularProgress,
    FormControl,
    Grid,
    IconButton,
    InputAdornment,
    InputLabel,
    MenuItem,
    Pagination,
    Select,
    type SelectChangeEvent,
    Stack,
    TextField,
    Typography,
} from '@mui/material';
import {Search, SwapVert} from '@mui/icons-material';

import {GameCard} from './GameCard';
import {useDebounce, useGameCatalog, useGameFilters} from '../../hooks';

interface GameCatalogProps {
    onGameSelect: (gameId: string) => void;
}

export const GameCatalog = ({ onGameSelect }: GameCatalogProps) => {
    const [filters, filterActions] = useGameFilters();
    const debouncedSearchTerm = useDebounce(filters.searchTerm, 300);
    const [catalogState, catalogActions] = useGameCatalog(filters, debouncedSearchTerm);

    const { games, loading, error, totalPages } = catalogState;
    const { loadGames } = catalogActions;

    const handleSearch = (e: React.ChangeEvent<HTMLInputElement>) => {
        filterActions.setSearchTerm(e.target.value);
    };

    const handleSortChange = (e: SelectChangeEvent) => {
        filterActions.setSortBy(e.target.value);
    };

    const handlePageSizeChange = (e: SelectChangeEvent<number>) => {
        filterActions.setPageSize(e.target.value as number);
    };

    const handlePageChange = (_event: React.ChangeEvent<unknown>, newPage: number) => {
        filterActions.setCurrentPage(newPage - 1);
    };

    if (loading) {
        return (
            <Box>
                <Typography variant="h2" gutterBottom>
                    Game Catalog
                </Typography>
                <Box
                    sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        py: 8,
                        gap: 2,
                    }}
                >
                    <CircularProgress size={60}/>
                    <Typography>Loading games...</Typography>
                </Box>
            </Box>
        );
    }

    if (error) {
        return (
            <Box>
                <Typography variant="h2" gutterBottom>
                    Game Catalog
                </Typography>
                <Box
                    sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        py: 8,
                        gap: 2,
                    }}
                >
                    <Typography color="error">⚠️ {error}</Typography>
                    <Button variant="contained" onClick={loadGames}>
                        Try Again
                    </Button>
                </Box>
            </Box>
        );
    }

    return (
        <Box>
            <Box sx={{
                display: 'flex', 
                justifyContent: 'space-between', 
                alignItems: 'center', 
                mb: 4,
                pb: 3,
                borderBottom: '1px solid',
                borderColor: 'rgba(192, 132, 252, 0.15)',
            }}>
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
                    🎮 Game Catalog
                </Typography>
                <Stack direction="row" spacing={1}>
                    <Button
                        variant={filters.filter === 'all' ? 'contained' : 'outlined'}
                        onClick={() => filterActions.setFilter('all')}
                        sx={filters.filter === 'all' ? {} : {
                            borderColor: 'rgba(192, 132, 252, 0.4)',
                            '&:hover': { borderColor: '#C084FC' }
                        }}
                    >
                        All Games
                    </Button>
                    <Button
                        variant={filters.filter === 'active' ? 'contained' : 'outlined'}
                        onClick={() => filterActions.setFilter('active')}
                        sx={filters.filter === 'active' ? {} : {
                            borderColor: 'rgba(192, 132, 252, 0.4)',
                            '&:hover': { borderColor: '#C084FC' }
                        }}
                    >
                        Active Only
                    </Button>
                </Stack>
            </Box>

            <Box sx={{
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.06) 0%, rgba(255, 135, 192, 0.04) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(192, 132, 252, 0.15)',
                borderRadius: 3,
                p: 2.5,
                mb: 4,
            }}>
                <Stack direction={{xs: 'column', md: 'row'}} spacing={2}>
                    <TextField
                        fullWidth
                        placeholder="Search games..."
                        value={filters.searchTerm}
                        onChange={handleSearch}
                        InputProps={{
                            startAdornment: (
                                <InputAdornment position="start">
                                    <Search sx={{ color: 'primary.main' }}/>
                                </InputAdornment>
                            ),
                        }}
                    />

                    <Stack direction="row" spacing={1} sx={{minWidth: {md: 400}}}>
                        <FormControl sx={{flexGrow: 1}}>
                            <InputLabel>Sort by</InputLabel>
                            <Select value={filters.sortBy} onChange={handleSortChange} label="Sort by">
                                <MenuItem value="name">Name</MenuItem>
                                <MenuItem value="date">Date Added</MenuItem>
                                <MenuItem value="status">Status</MenuItem>
                                <MenuItem value="online">Online Status</MenuItem>
                            </Select>
                        </FormControl>

                        <IconButton
                            onClick={filterActions.toggleSortOrder}
                            title={filters.sortOrder === 'asc' ? 'Ascending' : 'Descending'}
                            sx={{
                                border: 1, 
                                borderColor: 'rgba(192, 132, 252, 0.3)',
                                '&:hover': {
                                    borderColor: '#C084FC',
                                    bgcolor: 'rgba(192, 132, 252, 0.1)',
                                }
                            }}
                        >
                            <SwapVert sx={{transform: filters.sortOrder === 'desc' ? 'rotate(180deg)' : 'none'}}/>
                        </IconButton>

                        <FormControl sx={{minWidth: 120}}>
                            <InputLabel>Per page</InputLabel>
                            <Select value={filters.pageSize} onChange={handlePageSizeChange} label="Per page">
                                <MenuItem value={12}>12</MenuItem>
                                <MenuItem value={24}>24</MenuItem>
                                <MenuItem value={48}>48</MenuItem>
                                <MenuItem value={96}>96</MenuItem>
                            </Select>
                        </FormControl>
                    </Stack>
                </Stack>
            </Box>

            {games.length === 0 && !loading ? (
                <Box sx={{
                    textAlign: 'center', 
                    py: 10,
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                    backdropFilter: 'blur(8px)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
                    borderRadius: 3,
                }}>
                    <Typography variant="h4" sx={{ mb: 2, opacity: 0.8 }}>
                        {filters.searchTerm ? '🔍' : '🎮'}
                    </Typography>
                    <Typography variant="h6" color="text.secondary" gutterBottom>
                        {filters.searchTerm
                            ? 'No games found matching your search'
                            : 'No games registered yet'}
                    </Typography>
                    <Typography variant="body2" color="text.disabled">
                        {filters.searchTerm
                            ? 'Try a different search term'
                            : 'Games will appear here once they register with the platform'}
                    </Typography>
                </Box>
            ) : (
                <>
                    <Grid container spacing={3}>
                        {games.map((game) => (
                            <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={game.gameId}>
                                <GameCard game={game} onSelect={() => onGameSelect(game.gameId)}/>
                            </Grid>
                        ))}
                    </Grid>

                    {totalPages > 1 && (
                        <Box sx={{
                            display: 'flex', 
                            justifyContent: 'center', 
                            mt: 4,
                            pt: 3,
                            borderTop: '1px solid rgba(192, 132, 252, 0.15)',
                        }}>
                            <Pagination
                                count={totalPages}
                                page={filters.currentPage + 1}
                                onChange={handlePageChange}
                                color="primary"
                                size="large"
                                showFirstButton
                                showLastButton
                                sx={{
                                    '& .MuiPaginationItem-root': {
                                        borderColor: 'rgba(192, 132, 252, 0.3)',
                                    },
                                }}
                            />
                        </Box>
                    )}
                </>
            )}
        </Box>
    );
};
