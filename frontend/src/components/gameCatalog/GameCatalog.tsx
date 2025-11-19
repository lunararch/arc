import { GameCard } from './GameCard';
import './GameCatalog.css';
import { useDebounce, useGameFilters, useGameCatalog } from '../../hooks';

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
    
    const handleSortChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
        filterActions.setSortBy(e.target.value);
    };
    
    const handlePageSizeChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
        filterActions.setPageSize(Number(e.target.value));
    };
    
    const handlePageChange = (newPage: number) => {
        if (newPage >= 0 && newPage < totalPages) {
            filterActions.setCurrentPage(newPage);
        }
    };

    if (loading) {
        return (
            <div className="game-catalog">
                <div className="game-catalog__header">
                    <h2>Game Catalog</h2>
                </div>
                <div className="game-catalog__loading">
                    <div className="spinner"></div>
                    <p>Loading games...</p>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="game-catalog">
                <div className="game-catalog__header">
                    <h2>Game Catalog</h2>
                </div>
                <div className="game-catalog__error">
                    <p>⚠️ {error}</p>
                    <button className="btn-primary" onClick={loadGames}>
                        Try Again
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="game-catalog">
            <div className="game-catalog__header">
                <h2>Game Catalog</h2>
                <div className="game-catalog__filters">
                    <button 
                        className={filters.filter === 'all' ? 'btn-primary' : ''}
                        onClick={() => filterActions.setFilter('all')}
                    >
                        All Games
                    </button>
                    <button 
                        className={filters.filter === 'active' ? 'btn-primary' : ''}
                        onClick={() => filterActions.setFilter('active')}
                    >
                        Active Only
                    </button>
                </div>
            </div>

            <div className="game-catalog__controls">
                <div className="game-catalog__search">
                    <input
                        type="text"
                        placeholder="Search games..."
                        value={filters.searchTerm}
                        onChange={handleSearch}
                        className="search-input"
                    />
                    <span className="search-icon">🔍</span>
                </div>

                <div className="game-catalog__sort">
                    <label>Sort by:</label>
                    <select value={filters.sortBy} onChange={handleSortChange} className="sort-select">
                        <option value="name">Name</option>
                        <option value="date">Date Added</option>
                        <option value="status">Status</option>
                        <option value="online">Online Status</option>
                    </select>
                    <button 
                        className="sort-order-btn" 
                        onClick={filterActions.toggleSortOrder}
                        title={filters.sortOrder === 'asc' ? 'Ascending' : 'Descending'}
                    >
                        {filters.sortOrder === 'asc' ? '↑' : '↓'}
                    </button>
                </div>

                <div className="game-catalog__page-size">
                    <label>Per page:</label>
                    <select value={filters.pageSize} onChange={handlePageSizeChange} className="page-size-select">
                        <option value="12">12</option>
                        <option value="24">24</option>
                        <option value="48">48</option>
                        <option value="96">96</option>
                    </select>
                </div>
            </div>

            {games.length === 0 && !loading ? (
                <div className="game-catalog__empty">
                    <p className="text-lg text-muted">
                        {filters.searchTerm ? '🔍 No games found matching your search' : '🎮 No games registered yet'}
                    </p>
                    <p className="text-sm text-secondary">
                        {filters.searchTerm ? 'Try a different search term' : 'Games will appear here once they register with the platform'}
                    </p>
                </div>
            ) : (
                <>
                    <div className="game-catalog__grid">
                        {games.map((game) => (
                            <GameCard 
                                key={game.gameId} 
                                game={game} 
                                onSelect={onGameSelect}
                            />
                        ))}
                    </div>
                    
                    {totalPages > 1 && (
                        <div className="game-catalog__pagination">
                            <button
                                className="pagination-btn"
                                onClick={() => handlePageChange(0)}
                                disabled={filters.currentPage === 0}
                            >
                                ⏮ First
                            </button>
                            <button
                                className="pagination-btn"
                                onClick={() => handlePageChange(filters.currentPage - 1)}
                                disabled={filters.currentPage === 0}
                            >
                                ← Prev
                            </button>
                            
                            <div className="pagination-info">
                                Page {filters.currentPage + 1} of {totalPages}
                            </div>
                            
                            <button
                                className="pagination-btn"
                                onClick={() => handlePageChange(filters.currentPage + 1)}
                                disabled={filters.currentPage >= totalPages - 1}
                            >
                                Next →
                            </button>
                            <button
                                className="pagination-btn"
                                onClick={() => handlePageChange(totalPages - 1)}
                                disabled={filters.currentPage >= totalPages - 1}
                            >
                                Last ⏭
                            </button>
                        </div>
                    )}
                </>
            )}
        </div>
    );
};
