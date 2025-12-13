import {useQuery} from '@tanstack/react-query';
import type {GameCatalogEntry} from '../services/api';
import {api} from '../services/api';
import type {GameFilters} from './useGameFilters';
import {useMemo} from 'react';

export interface GameCatalogState {
    games: GameCatalogEntry[];
    loading: boolean;
    error: string | null;
    totalGames: number;
    totalPages: number;
}

export interface GameCatalogActions {
    loadGames: () => Promise<void>;
}

export function useGameCatalog(
    filters: GameFilters,
    debouncedSearchTerm: string
): [GameCatalogState, GameCatalogActions] {
    const params = useMemo(() => ({
        search: debouncedSearchTerm || undefined,
        sortBy: filters.sortBy,
        sortOrder: filters.sortOrder,
    }), [debouncedSearchTerm, filters.sortBy, filters.sortOrder]);

    const {data: allGames = [], isLoading, isError, error: queryError, refetch} = useQuery({
        queryKey: ['games', filters.filter, params],
        queryFn: async () => {
            try {
                return filters.filter === 'active'
                    ? await api.getActiveGames(params)
                    : await api.getAllGames(params);
            } catch (err) {
                console.error('[useGameCatalog] Error fetching games', err);
                throw err;
            }
        },
        staleTime: 1000,
    });

    const totalGames = allGames.length;
    const totalPages = Math.ceil(totalGames / filters.pageSize);

    const paginatedGames = useMemo(() => {
        const start = filters.currentPage * filters.pageSize;
        const end = start + filters.pageSize;
        return allGames.slice(start, end);
    }, [allGames, filters.currentPage, filters.pageSize]);

    const state: GameCatalogState = {
        games: paginatedGames,
        loading: isLoading,
        error: isError ? (queryError?.message || 'Failed to load games. Please try again later.') : null,
        totalGames,
        totalPages,
    };

    const actions: GameCatalogActions = {
        loadGames: async () => {
            await refetch();
        },
    };

    return [state, actions];
}
