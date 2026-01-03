import { useState } from 'react';
import {
    Box,
    FormControl,
    IconButton,
    InputAdornment,
    InputLabel,
    MenuItem,
    Select,
    Stack,
    TextField,
    Typography,
} from '@mui/material';
import { Search, SwapVert } from '@mui/icons-material';

export type SortOption = 'name' | 'players' | 'price' | 'date';
export type SortOrder = 'asc' | 'desc';

export interface GameFilterState {
    searchTerm: string;
    sortBy: SortOption;
    sortOrder: SortOrder;
}

interface GameFilterProps {
    searchTerm: string;
    sortBy: SortOption;
    sortOrder: SortOrder;
    onSearchChange: (value: string) => void;
    onSortByChange: (value: SortOption) => void;
    onSortOrderToggle: () => void;
    showPriceSort?: boolean;
    showDateSort?: boolean;
    showPlayerSort?: boolean;
    resultCount?: number;
}

export const GameFilter = ({
    searchTerm,
    sortBy,
    sortOrder,
    onSearchChange,
    onSortByChange,
    onSortOrderToggle,
    showPriceSort = false,
    showDateSort = false,
    showPlayerSort = true,
    resultCount,
}: GameFilterProps) => {
    return (
        <Box sx={{ mb: 3 }}>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
                <TextField
                    fullWidth
                    placeholder="Search games..."
                    value={searchTerm}
                    onChange={(e) => onSearchChange(e.target.value)}
                    InputProps={{
                        startAdornment: (
                            <InputAdornment position="start">
                                <Search />
                            </InputAdornment>
                        ),
                    }}
                />

                <Stack direction="row" spacing={1} sx={{ minWidth: { md: 350 } }}>
                    <FormControl sx={{ flexGrow: 1, minWidth: 140 }}>
                        <InputLabel>Sort by</InputLabel>
                        <Select
                            value={sortBy}
                            onChange={(e) => onSortByChange(e.target.value as SortOption)}
                            label="Sort by"
                        >
                            <MenuItem value="name">Name</MenuItem>
                            {showPlayerSort && <MenuItem value="players">Players</MenuItem>}
                            {showPriceSort && <MenuItem value="price">Price</MenuItem>}
                            {showDateSort && <MenuItem value="date">Date</MenuItem>}
                        </Select>
                    </FormControl>

                    <IconButton
                        onClick={onSortOrderToggle}
                        title={sortOrder === 'asc' ? 'Ascending' : 'Descending'}
                        sx={{ border: 1, borderColor: 'divider' }}
                    >
                        <SwapVert
                            sx={{
                                transform: sortOrder === 'desc' ? 'rotate(180deg)' : 'none',
                                transition: 'transform 0.3s',
                            }}
                        />
                    </IconButton>
                </Stack>
            </Stack>

            {resultCount !== undefined && (
                <Typography variant="body2" color="text.secondary" sx={{ mt: 2 }}>
                    {resultCount} game{resultCount !== 1 ? 's' : ''} found
                </Typography>
            )}
        </Box>
    );
};

export const useGameFilter = (initialSortBy: SortOption = 'name') => {
    const [filterState, setFilterState] = useState<GameFilterState>({
        searchTerm: '',
        sortBy: initialSortBy,
        sortOrder: 'asc',
    });

    const handlers = {
        setSearchTerm: (value: string) =>
            setFilterState((prev) => ({ ...prev, searchTerm: value })),
        setSortBy: (value: SortOption) =>
            setFilterState((prev) => ({ ...prev, sortBy: value })),
        toggleSortOrder: () =>
            setFilterState((prev) => ({
                ...prev,
                sortOrder: prev.sortOrder === 'asc' ? 'desc' : 'asc',
            })),
    };

    return [filterState, handlers] as const;
};

export function filterAndSortGames<T extends { name: string; currentPlayersCount?: number }>(
    games: T[],
    filterState: GameFilterState,
    customSort?: (a: T, b: T, sortBy: SortOption) => number
): T[] {
    let filtered = games;

    // Apply search filter
    if (filterState.searchTerm) {
        const searchLower = filterState.searchTerm.toLowerCase();
        filtered = filtered.filter((game) =>
            game.name.toLowerCase().includes(searchLower)
        );
    }

    const sorted = [...filtered].sort((a, b) => {
        let comparison = 0;

        if (customSort) {
            comparison = customSort(a, b, filterState.sortBy);
        } else {
            switch (filterState.sortBy) {
                case 'name':
                    comparison = a.name.localeCompare(b.name);
                    break;
                case 'players':
                    comparison = (a.currentPlayersCount || 0) - (b.currentPlayersCount || 0);
                    break;
                default:
                    comparison = 0;
            }
        }

        return filterState.sortOrder === 'asc' ? comparison : -comparison;
    });

    return sorted;
}
