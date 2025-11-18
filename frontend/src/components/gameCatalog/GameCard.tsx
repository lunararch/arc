import type { GameCatalogEntry } from '../../services/api';
import './GameCard.css';

interface GameCardProps {
    game: GameCatalogEntry;
    onSelect: (gameId: string) => void;
}

export const GameCard = ({ game, onSelect }: GameCardProps) => {
    const handlePlayGame = () => {
        if (game.isOnline) {
            onSelect(game.gameId);
        }
    };

    return (
        <div className="game-card card">
            <div className="game-card__header">
                {game.iconUrl ? (
                    <img 
                        src={game.iconUrl} 
                        alt={`${game.name} icon`} 
                        className="game-card__icon"
                        onError={(e) => {
                            e.currentTarget.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="100" height="100"%3E%3Crect width="100" height="100" fill="%23646cff"/%3E%3Ctext x="50%25" y="50%25" dominant-baseline="middle" text-anchor="middle" font-family="Arial" font-size="40" fill="white"%3E🎮%3C/text%3E%3C/svg%3E';
                        }}
                    />
                ) : (
                    <div className="game-card__icon-placeholder">
                        🎮
                    </div>
                )}
                <div className="game-card__status">
                    <span className={`status-badge ${game.isOnline ? 'status-online' : 'status-offline'}`}>
                        {game.isOnline ? '🟢 Online' : '🔴 Offline'}
                    </span>
                </div>
            </div>

            <div className="game-card__content">
                <h3 className="game-card__title">{game.name}</h3>
                <p className="game-card__description text-secondary">{game.description}</p>
                
                <div className="game-card__meta">
                    <span className="game-card__version text-muted">v{game.version}</span>
                    <span className="game-card__status-text text-muted">{game.status}</span>
                </div>

                {game.achievements && game.achievements.length > 0 && (
                    <div className="game-card__achievements">
                        <span className="text-sm text-muted">
                            🏆 {game.achievements.length} Achievement{game.achievements.length !== 1 ? 's' : ''}
                        </span>
                    </div>
                )}
            </div>

            <div className="game-card__actions">
                <button 
                    className="btn-primary" 
                    onClick={handlePlayGame}
                    disabled={!game.isOnline}
                >
                    {game.isOnline ? 'Join Lobby' : 'Unavailable'}
                </button>
            </div>
        </div>
    );
};
