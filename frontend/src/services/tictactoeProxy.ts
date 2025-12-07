import { getKeycloak } from '../keycloak';

const TIC_TAC_TOE_BASE = import.meta.env.VITE_API_URL || '/api/game';

export interface MoveDto {
  moveNumber: number;
  player: string;
  row: number;
  col: number;
  timestamp: string;
}

function getAuthHeaders(): HeadersInit {
  const headers: HeadersInit = {
    'Content-Type': 'application/json'
  };

  const kc = getKeycloak();
  if (kc.token) {
    headers['Authorization'] = `Bearer ${kc.token}`;
  }

  return headers;
}

export async function getTicTacToeMoveHistory(gameId: string): Promise<MoveDto[]> {
  const res = await fetch(`${TIC_TAC_TOE_BASE}/games/${gameId}/move-history`, {
    headers: getAuthHeaders()
  });
  if (!res.ok) throw new Error('Failed to fetch move history from tic-tac-toe service');
  return res.json();
}
