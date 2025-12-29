import {apiCall} from './api';
import type {Lobby, LobbyInvite} from '../types/lobby';

const LOBBY_BASE = import.meta.env.VITE_API_URL || '/lobby';

export const lobbyInviteApi = {
    sendInvite: (lobbyId: string, inviteeId: string) => {
        return apiCall<LobbyInvite>(`${LOBBY_BASE}/${lobbyId}/invite`, {
            method: 'POST',
            body: JSON.stringify({inviteeId}),
        });
    },

    getMyPendingInvites: () => {
        return apiCall<LobbyInvite[]>(`${LOBBY_BASE}/invites/pending`);
    },

    getPendingInviteCount: () => {
        return apiCall<{ count: number }>(`${LOBBY_BASE}/invites/count`);
    },

    getLobbyInvites: (lobbyId: string) => {
        return apiCall<LobbyInvite[]>(`${LOBBY_BASE}/${lobbyId}/invites`);
    },

    acceptInvite: (inviteId: string) => {
        return apiCall<Lobby>(`${LOBBY_BASE}/invites/${inviteId}/accept`, {
            method: 'POST',
        });
    },

    declineInvite: (inviteId: string) => {
        return apiCall<{ message: string }>(`${LOBBY_BASE}/invites/${inviteId}/decline`, {
            method: 'POST',
        });
    },

    cancelInvite: (inviteId: string) => {
        return apiCall<{ message: string }>(`${LOBBY_BASE}/invites/${inviteId}`, {
            method: 'DELETE',
        });
    },
};
