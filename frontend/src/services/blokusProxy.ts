import { getKeycloak } from '../keycloak';

const BLOKUS_BASE = import.meta.env.VITE_API_URL || '/api/blokus';

export interface BlokusMoveDto {
  moveNumber: number;
  playerId: string;
  playerColor: 'BLUE' | 'YELLOW' | 'RED' | 'GREEN';
  pieceName: string | null;
  x: number;
  y: number;
  rotationCount: number;
  flipped: boolean;
  isPass: boolean;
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

export async function getBlokusMoveHistory(gameId: string): Promise<BlokusMoveDto[]> {
  const res = await fetch(`${BLOKUS_BASE}/games/${gameId}/move-history`, {
    headers: getAuthHeaders()
  });
  if (!res.ok) throw new Error('Failed to fetch move history from blokus service');
  return res.json();
}
