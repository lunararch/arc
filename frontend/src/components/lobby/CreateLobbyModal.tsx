import { useState } from 'react';
import type { CreateLobbyRequest } from '../../types/lobby';

interface CreateLobbyModalProps {
  gameId: string;
  gameName: string;
  onSubmit: (request: CreateLobbyRequest) => void;
  onClose: () => void;
}

export default function CreateLobbyModal({ gameId, gameName, onSubmit, onClose }: CreateLobbyModalProps) {
  const [name, setName] = useState(`${gameName} Match`);
  const [minPlayers, setMinPlayers] = useState(2);
  const [maxPlayers, setMaxPlayers] = useState(4);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit({
      gameId,
      name,
      minPlayers,
      maxPlayers,
    });
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <h2>Create Lobby</h2>
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="lobbyName">Lobby Name</label>
            <input
              id="lobbyName"
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              placeholder="Enter lobby name"
            />
          </div>

          <div className="form-group">
            <label htmlFor="minPlayers">Min Players</label>
            <input
              id="minPlayers"
              type="number"
              min="1"
              max={maxPlayers}
              value={minPlayers}
              onChange={(e) => setMinPlayers(parseInt(e.target.value))}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="maxPlayers">Max Players</label>
            <input
              id="maxPlayers"
              type="number"
              min={minPlayers}
              max="10"
              value={maxPlayers}
              onChange={(e) => setMaxPlayers(parseInt(e.target.value))}
              required
            />
          </div>

          <div className="form-actions">
            <button type="button" onClick={onClose} className="btn-secondary">
              Cancel
            </button>
            <button type="submit" className="btn-primary">
              Create Lobby
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
