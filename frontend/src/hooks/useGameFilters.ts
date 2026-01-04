import {useState} from 'react';
import type {GameFilterState, SortOption} from "../components/common";

export interface GameFilters {
    filter: 'all' | 'active';
    searchTerm: string;
    sortBy: string;
    sortOrder: 'asc' | 'desc';
    currentPage: number;
    pageSize: number;
}

export interface GameFiltersActions {
    setFilter: (filter: 'all' | 'active') => void;
    setSearchTerm: (searchTerm: string) => void;
    setSortBy: (sortBy: string) => void;
    setSortOrder: (sortOrder: 'asc' | 'desc') => void;
    toggleSortOrder: () => void;
    setCurrentPage: (page: number) => void;
    setPageSize: (pageSize: number) => void;
}


export const useGameFilter = (initialSortBy: SortOption = 'name') => {
    const [filterState, setFilterState] = useState<GameFilterState>({
        searchTerm: '',
        sortBy: initialSortBy,
        sortOrder: 'asc',
    });

    const handlers = {
        setSearchTerm: (value: string) =>
            setFilterState((prev) => ({...prev, searchTerm: value})),
        setSortBy: (value: SortOption) =>
            setFilterState((prev) => ({...prev, sortBy: value})),
        toggleSortOrder: () =>
            setFilterState((prev) => ({
                ...prev,
                sortOrder: prev.sortOrder === 'asc' ? 'desc' : 'asc',
            })),
    };

    return [filterState, handlers] as const;
};




export function useGameFilters(): [GameFilters, GameFiltersActions] {
    const [filter, setFilter] = useState<'all' | 'active'>('all');
    const [searchTerm, setSearchTerm] = useState('');
    const [sortBy, setSortBy] = useState<string>('name');
    const [sortOrder, setSortOrder] = useState<'asc' | 'desc'>('asc');
    const [currentPage, setCurrentPage] = useState(0);
    const [pageSize, setPageSize] = useState(12);

    const toggleSortOrder = () => {
        setSortOrder(prev => prev === 'asc' ? 'desc' : 'asc');
        setCurrentPage(0);
    };

    const filters: GameFilters = {
        filter,
        searchTerm,
        sortBy,
        sortOrder,
        currentPage,
        pageSize,
    };

    const setFilterAction = (f: 'all' | 'active') => {
        setFilter(f);
        setCurrentPage(0);
    };

    const setSearchTermAction = (s: string) => {
        setSearchTerm(s);
        setCurrentPage(0);
    };

    const setSortByAction = (s: string) => {
        setSortBy(s);
        setCurrentPage(0);
    };

    const setSortOrderAction = (o: 'asc' | 'desc') => {
        setSortOrder(o);
        setCurrentPage(0);
    };

    const setCurrentPageAction = (p: number) => setCurrentPage(p);

    const setPageSizeAction = (ps: number) => {
        setPageSize(ps);
        setCurrentPage(0);
    };

    const actions: GameFiltersActions = {
        setFilter: setFilterAction,
        setSearchTerm: setSearchTermAction,
        setSortBy: setSortByAction,
        setSortOrder: setSortOrderAction,
        toggleSortOrder,
        setCurrentPage: setCurrentPageAction,
        setPageSize: setPageSizeAction,
    };

    return [filters, actions];
}
