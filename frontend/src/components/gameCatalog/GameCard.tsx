import type { GameCatalogEntry } from '../../services/api';
import './GameCard.css';

interface GameCardProps {
    game: GameCatalogEntry;
    onSelect: (gameId: string) => void;
}

export const GameCard = ({ game, onSelect }: GameCardProps) => {

    const handleCardClick = () => {
        if (game.isOnline) {
            onSelect(game.gameId);
        }
    };

    return (
        <div 
            className={`game-card ${game.isOnline ? 'game-card--clickable' : 'game-card--disabled'}`}
            onClick={handleCardClick}
        >
            <div className="game-card__image-container">
                {game.iconUrl ? (
                    <img 
                        src={game.iconUrl} 
                        alt={`${game.name} cover`} 
                        className="game-card__image"
                        onError={(e) => {
                            e.currentTarget.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="400" height="500"%3E%3Cdefs%3E%3ClinearGradient id="grad" x1="0%25" y1="0%25" x2="100%25" y2="100%25"%3E%3Cstop offset="0%25" style="stop-color:%23646cff;stop-opacity:1" /%3E%3Cstop offset="100%25" style="stop-color:%231a1a2e;stop-opacity:1" /%3E%3C/linearGradient%3E%3C/defs%3E%3Crect width="400" height="500" fill="url(%23grad)"/%3E%3Ctext x="50%25" y="50%25" dominant-baseline="middle" text-anchor="middle" font-family="Arial" font-size="100" fill="white"%3E🎮%3C/text%3E%3C/svg%3E';
                        }}
                    />
                ) : (
                    <div className="game-card__image-placeholder">
                        <span className="game-card__placeholder-icon">🎮</span>
                    </div>
                )}
                
                <div className="game-card__overlay"></div>
                
                <div className="game-card__status-badge">
                    <span className={`status-indicator ${game.isOnline ? 'status-indicator--online' : 'status-indicator--offline'}`}>
                        {game.isOnline ? 'ONLINE' : 'OFFLINE'}
                    </span>
                </div>
            </div>

            <div className="game-card__content">
                <h3 className="game-card__title">{game.name}</h3>
                {!game.isOnline && (
                    <div className="game-card__unavailable">
                        Currently Unavailable
                    </div>
                )}
            </div>
        </div>
    );
};
