import React from 'react';
import type { Lobby } from '../../types/lobby';
import PlayerName from './PlayerName';

export function formatLobbyTitle(lobby: Lobby | null | undefined): React.ReactNode {
  if (!lobby) return null;
  const name = lobby.name ?? '';

  if (/^rematch\b/i.test(name)) {
    const firstId = lobby.participantIds && lobby.participantIds.length > 0 ? lobby.participantIds[0] : undefined;
    const secondId = lobby.participantIds && lobby.participantIds.length > 1 ? lobby.participantIds[1] : undefined;

    const left = lobby.winnerId ?? firstId;
    const right = lobby.loserId ?? secondId ?? firstId;

    if (left || right) {
      return (
        <>
          Rematch —{' '}
          {left ? <PlayerName id={left} name={lobby.winnerName ?? undefined} /> : (lobby.winnerName ?? 'Player 1')}
          {' '}—{' '}
          {right ? <PlayerName id={right} name={lobby.loserName ?? undefined} /> : (lobby.loserName ?? 'Player 2')}
        </>
      );
    }

    return 'Rematch';
  }

  return name;
}

export default formatLobbyTitle;
