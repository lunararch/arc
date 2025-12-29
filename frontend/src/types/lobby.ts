export enum LobbyStatus {
  WAITING = 'WAITING',
  FULL = 'FULL',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED'
}

export interface Lobby {
  lobbyId: string;
  gameId: string;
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

export enum InviteStatus {
    PENDING = 'PENDING',
    ACCEPTED = 'ACCEPTED',
    DECLINED = 'DECLINED',
    EXPIRED = 'EXPIRED'
}

export interface LobbyInvite {
    id: string;
    lobbyId: string;
    senderId: string;
    senderUsername: string;
    senderDisplayName: string;
    senderAvatarUrl: string | null;
    inviteeId: string;
    inviteeUsername: string;
    inviteeDisplayName: string;
    inviteeAvatarUrl: string | null;
    gameName: string;
    lobbyName: string;
    status: InviteStatus;
    createdAt: string;
}
