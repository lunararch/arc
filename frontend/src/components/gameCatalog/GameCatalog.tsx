import { useEffect, useState } from 'react';
import { api } from '../../services/api';
import type { GameCatalogEntry } from '../../services/api';
import { GameCard } from './GameCard';
import './GameCatalog.css';

interface GameCatalogProps {
    onGameSelect: (gameId: string) => void;
}

export const GameCatalog = ({ onGameSelect }: GameCatalogProps) => {
    const [games, setGames] = useState<GameCatalogEntry[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'active'>('all');

    useEffect(() => {
        loadGames();
    }, [filter]);

    const loadGames = async () => {
        try {
            setLoading(true);
            setError(null);
            
            const gameList = filter === 'active' 
                ? await api.getActiveGames()
                : await api.getAllGames();
            
            setGames(gameList);
        } catch (err) {
            console.error('Failed to load games:', err);
            setError('Failed to load games. Please try again later.');
        } finally {
            setLoading(false);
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
                        className={filter === 'all' ? 'btn-primary' : ''}
                        onClick={() => setFilter('all')}
                    >
                        All Games ({games.length})
                    </button>
                    <button 
                        className={filter === 'active' ? 'btn-primary' : ''}
                        onClick={() => setFilter('active')}
                    >
                        Active Only
                    </button>
                </div>
            </div>

            {games.length === 0 ? (
                <div className="game-catalog__empty">
                    <p className="text-lg text-muted">
                        🎮 No games registered yet
                    </p>
                    <p className="text-sm text-secondary">
                        Games will appear here once they register with the platform
                    </p>
                </div>
            ) : (
                <div className="game-catalog__grid">
                    {games.map((game) => (
                        <GameCard 
                            key={game.gameId} 
                            game={game} 
                            onSelect={onGameSelect}
                        />
                    ))}
                </div>
            )}
        </div>
    );
};
