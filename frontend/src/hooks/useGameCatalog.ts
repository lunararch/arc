import { useEffect, useState } from 'react';
import { api } from '../services/api';
import type { GameCatalogEntry } from '../services/api';
import type { GameFilters } from './useGameFilters';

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
    const [games, setGames] = useState<GameCatalogEntry[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [totalGames, setTotalGames] = useState(0);

    const totalPages = Math.ceil(totalGames / filters.pageSize);

    const loadGames = async () => {
        try {
            setLoading(true);
            setError(null);
            
            const params = {
                search: debouncedSearchTerm || undefined,
                sortBy: filters.sortBy,
                sortOrder: filters.sortOrder,
            };
            
            const allGames = filters.filter === 'active' 
                ? await api.getActiveGames(params)
                : await api.getAllGames(params);
            
            setTotalGames(allGames.length);
            
            const start = filters.currentPage * filters.pageSize;
            const end = start + filters.pageSize;
            const paginatedGames = allGames.slice(start, end);
            
            setGames(paginatedGames);
        } catch (err) {
            console.error('Failed to load games:', err);
            setError('Failed to load games. Please try again later.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadGames();
    }, [filters.filter, debouncedSearchTerm, filters.sortBy, filters.sortOrder, filters.currentPage, filters.pageSize]);

    const state: GameCatalogState = {
        games,
        loading,
        error,
        totalGames,
        totalPages,
    };

    const actions: GameCatalogActions = {
        loadGames,
    };

    return [state, actions];
}
