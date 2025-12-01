export enum ChatRoomType {
  GAME = 'GAME',
  DIRECT = 'DIRECT',
  GROUP = 'GROUP'
}

export interface ChatRoom {
  id: string;
  name: string;
  type: ChatRoomType;
  gameSessionId?: string;
  participantIds: string[];
  createdAt: string;
  lastActivityAt: string;
}

export interface ChatMessage {
  id: string;
  chatRoomId: string;
  senderId: string;
  senderUsername: string;
  content: string;
  sentAt: string;
  edited: boolean;
  editedAt?: string;
}

export interface SendMessageRequest {
  content: string;
}

export interface CreateDirectChatRequest {
  otherUserId?: string;
  otherUsername?: string;
}

export interface CreateGroupChatRequest {
  name: string;
  participantIds: string[];
}

export interface CreateGameChatRequest {
  gameSessionId: string;
  gameName: string;
  playerIds: string[];
}

export interface AddParticipantRequest {
  userId: string;
}

export interface UserProfile {
  id: string;
  keycloakId: string;
  username: string;
  email?: string;
  displayName?: string;
  avatarUrl?: string;
  bio?: string;
}
