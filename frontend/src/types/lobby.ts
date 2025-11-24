export enum LobbyStatus {
  WAITING = 'WAITING',
  FULL = 'FULL',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED'
}

export interface Lobby {
  lobbyId: string;
  gameId: string;
  externalGameId?: string;
  name: string;
  hostUserId: string;
  currentPlayers: number;
  participantIds: string[];
  minPlayers: number;
  maxPlayers: number;
  status: LobbyStatus;
  createdAt: string;
  startedAt?: string;
  endedAt?: string;
  readyParticipantIds: string[];
  readyStartTime?: string;
  allPlayersReady: boolean;
  canAutoStart: boolean;
  winnerId?: string;
  loserId?: string;
  winnerName?: string;
  loserName?: string;
}

export interface CreateLobbyRequest {
  gameId: string;
  name: string;
  minPlayers: number;
  maxPlayers: number;
}
