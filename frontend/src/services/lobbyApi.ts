import {apiCall} from './api';
import type {CreateLobbyRequest, Lobby} from '../types/lobby';
import {LobbyStatus} from '../types/lobby';

const LOBBY_BASE = import.meta.env.VITE_API_URL || '/lobby';

export const lobbyApi = {
    createLobby: (request: CreateLobbyRequest) => {
        return apiCall<Lobby>(`${LOBBY_BASE}`, {
      method: 'POST',
      body: JSON.stringify(request),
        });
    },

    getLobby: (lobbyId: string) => {
        return apiCall<Lobby>(`${LOBBY_BASE}/${lobbyId}`);
    },

  getLobbiesForGame: (gameId: string, status?: LobbyStatus) => {
    const params = status ? `?status=${status}` : '';
    return apiCall<Lobby[]>(`${LOBBY_BASE}/game/${gameId}${params}`);
  },

    joinLobby: (lobbyId: string) => {
        return apiCall<Lobby>(`${LOBBY_BASE}/${lobbyId}/join`, {
      method: 'POST',
        });
    },

    leaveLobby: (lobbyId: string) => {
        return apiCall<Lobby | { message: string }>(`${LOBBY_BASE}/${lobbyId}/leave`, {
      method: 'PUT',
        });
    },

    setReady: (lobbyId: string, ready: boolean) => {
        return apiCall<Lobby>(`${LOBBY_BASE}/${lobbyId}/ready?ready=${ready}`, {
      method: 'POST',
        });
    },

    checkAutoStart: (lobbyId: string) => {
        return apiCall<Lobby | { autoStarted: false }>(`${LOBBY_BASE}/${lobbyId}/check-auto-start`, {
      method: 'PUT',
        });
    },

    startGame: (lobbyId: string) => {
        return apiCall<Lobby>(`${LOBBY_BASE}/${lobbyId}/start`, {
      method: 'PUT',
        });
    },

    completeLobby: (lobbyId: string) => {
        return apiCall<Lobby>(`${LOBBY_BASE}/${lobbyId}/complete`, {
      method: 'PUT',
        });
    },

    deleteLobby: (lobbyId: string) => {
        return apiCall<void>(`${LOBBY_BASE}/${lobbyId}`, {
      method: 'DELETE',
        });
    },
};
