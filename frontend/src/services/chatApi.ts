import {apiCall} from './api';
import type {
    AddParticipantRequest,
    ChatMessage,
    ChatRoom,
    CreateDirectChatRequest,
    CreateGameChatRequest,
    CreateGroupChatRequest,
    SendMessageRequest,
    UserProfile
} from '../types/chat';

const CHAT_BASE = import.meta.env.VITE_API_URL || '/chat';

export const chatApi = {

    getChatRooms: () => {
        return apiCall<ChatRoom[]>(`${CHAT_BASE}/rooms`);
    },

    getChatRoom: (roomId: string) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/${roomId}`);
    },

    getChatRoomByGameSession: (gameSessionId: string) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/game/${gameSessionId}`);
    },

    createGameChatRoom: (request: CreateGameChatRequest) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/game`, {
      method: 'POST',
      body: JSON.stringify(request),
        });
    },

    createOrGetDirectChat: (request: CreateDirectChatRequest) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/direct`, {
      method: 'POST',
      body: JSON.stringify(request),
        });
    },

    createGroupChatRoom: (request: CreateGroupChatRequest) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/group`, {
      method: 'POST',
      body: JSON.stringify(request),
        });
    },

    addParticipant: (roomId: string, request: AddParticipantRequest) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/${roomId}/participants`, {
      method: 'POST',
      body: JSON.stringify(request),
        });
    },

    removeParticipant: (roomId: string, userId: string) => {
        return apiCall<ChatRoom>(`${CHAT_BASE}/rooms/${roomId}/participants/${userId}`, {
      method: 'DELETE',
        });
    },

    leaveChatRoom: (roomId: string) => {
        return apiCall<void>(`${CHAT_BASE}/rooms/${roomId}/leave`, {
      method: 'POST',
        });
    },

    sendMessage: (roomId: string, request: SendMessageRequest) => {
        return apiCall<ChatMessage>(`${CHAT_BASE}/rooms/${roomId}/messages`, {
      method: 'POST',
      body: JSON.stringify(request),
        });
    },

    getMessages: (roomId: string, limit = 50, offset = 0) => {
        return apiCall<ChatMessage[]>(`${CHAT_BASE}/rooms/${roomId}/messages?limit=${limit}&offset=${offset}`);
    },

    getMessagesSince: (roomId: string, since: string) => {
        return apiCall<ChatMessage[]>(`${CHAT_BASE}/rooms/${roomId}/messages/since?since=${encodeURIComponent(since)}`);
    },

    getMessageCount: (roomId: string) => {
        return apiCall<number>(`${CHAT_BASE}/rooms/${roomId}/messages/count`);
    },

    searchUsers: (query: string, limit = 10) => {
        return apiCall<UserProfile[]>(`/profile/search?query=${encodeURIComponent(query)}&limit=${limit}`);
    },

    getProfileById: (id: string) => {
        return apiCall<UserProfile>(`/profile/${id}`);
    },
};
