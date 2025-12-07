import { apiCall } from './api';
import type {
  ChatRoom,
  ChatMessage,
  SendMessageRequest,
  CreateDirectChatRequest,
  CreateGroupChatRequest,
  CreateGameChatRequest,
  AddParticipantRequest,
  UserProfile
} from '../types/chat';

const CHAT_BASE = import.meta.env.VITE_API_URL || '/chat';

export const chatApi = {

  getChatRooms: () => 
    apiCall<ChatRoom[]>(`${CHAT_BASE}/rooms`),

  getChatRoom: (roomId: string) => 
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/${roomId}`),

  getChatRoomByGameSession: (gameSessionId: string) => 
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/game/${gameSessionId}`),

  createGameChatRoom: (request: CreateGameChatRequest) =>
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/game`, {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  createOrGetDirectChat: (request: CreateDirectChatRequest) =>
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/direct`, {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  createGroupChatRoom: (request: CreateGroupChatRequest) =>
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/group`, {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  addParticipant: (roomId: string, request: AddParticipantRequest) =>
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/${roomId}/participants`, {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  removeParticipant: (roomId: string, userId: string) =>
    apiCall<ChatRoom>(`${CHAT_BASE}/rooms/${roomId}/participants/${userId}`, {
      method: 'DELETE',
    }),

  leaveChatRoom: (roomId: string) =>
    apiCall<void>(`${CHAT_BASE}/rooms/${roomId}/leave`, {
      method: 'POST',
    }),

  sendMessage: (roomId: string, request: SendMessageRequest) =>
    apiCall<ChatMessage>(`${CHAT_BASE}/rooms/${roomId}/messages`, {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  getMessages: (roomId: string, limit = 50, offset = 0) =>
    apiCall<ChatMessage[]>(`${CHAT_BASE}/rooms/${roomId}/messages?limit=${limit}&offset=${offset}`),

  getMessagesSince: (roomId: string, since: string) =>
    apiCall<ChatMessage[]>(`${CHAT_BASE}/rooms/${roomId}/messages/since?since=${encodeURIComponent(since)}`),

  getMessageCount: (roomId: string) =>
    apiCall<number>(`${CHAT_BASE}/rooms/${roomId}/messages/count`),

  searchUsers: (query: string, limit = 10) =>
    apiCall<UserProfile[]>(`/profile/search?query=${encodeURIComponent(query)}&limit=${limit}`),

  getProfileById: (id: string) =>
    apiCall<UserProfile>(`/profile/${id}`),
};
