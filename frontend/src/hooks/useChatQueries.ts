import { useQuery } from '@tanstack/react-query';
import { chatApi } from '../services/chatApi';
import type { UserProfile } from '../types/chat';
import {
  CHAT_ROOMS_STALE_TIME,
  CHAT_ROOMS_REFETCH_INTERVAL,
  CHAT_ROOM_STALE_TIME,
  CHAT_MESSAGES_STALE_TIME,
  CHAT_MESSAGES_POLLING_STALE_TIME,
  CHAT_MESSAGES_REFETCH_INTERVAL,
  USER_SEARCH_STALE_TIME,
  USER_PROFILE_STALE_TIME,
  MIN_SEARCH_QUERY_LENGTH,
  DEFAULT_SEARCH_LIMIT,
  DEFAULT_MESSAGE_LIMIT,
} from '../constants';

export function useChatRooms() {
  return useQuery({
    queryKey: ['chatRooms'],
    queryFn: chatApi.getChatRooms,
    staleTime: CHAT_ROOMS_STALE_TIME,
    refetchInterval: CHAT_ROOMS_REFETCH_INTERVAL,
  });
}

export function useChatRoom(roomId: string | undefined) {
  return useQuery({
    queryKey: ['chatRoom', roomId],
    queryFn: () => chatApi.getChatRoom(roomId!),
    enabled: !!roomId,
    staleTime: CHAT_ROOM_STALE_TIME,
  });
}

export function useChatRoomByGameSession(gameSessionId: string | undefined) {
  return useQuery({
    queryKey: ['chatRoom', 'game', gameSessionId],
    queryFn: () => chatApi.getChatRoomByGameSession(gameSessionId!),
    enabled: !!gameSessionId,
    staleTime: CHAT_ROOM_STALE_TIME,
    retry: false,
  });
}

export function useChatMessages(roomId: string | undefined, limit = DEFAULT_MESSAGE_LIMIT, offset = 0) {
  return useQuery({
    queryKey: ['chatMessages', roomId, limit, offset],
    queryFn: () => chatApi.getMessages(roomId!, limit, offset),
    enabled: !!roomId,
    staleTime: CHAT_MESSAGES_STALE_TIME,
  });
}

export function useChatMessagesSince(roomId: string | undefined, since: string | undefined, enabled = true) {
  return useQuery({
    queryKey: ['chatMessagesSince', roomId, since],
    queryFn: () => chatApi.getMessagesSince(roomId!, since!),
    enabled: !!roomId && !!since && enabled,
    refetchInterval: CHAT_MESSAGES_REFETCH_INTERVAL,
    staleTime: CHAT_MESSAGES_POLLING_STALE_TIME,
  });
}

export function useSearchUsers(query: string) {
  return useQuery({
    queryKey: ['userSearch', query],
    queryFn: () => chatApi.searchUsers(query, DEFAULT_SEARCH_LIMIT),
    enabled: query.length >= MIN_SEARCH_QUERY_LENGTH,
    staleTime: USER_SEARCH_STALE_TIME,
  });
}

export function useUserProfile(userId: string | undefined) {
  return useQuery<UserProfile>({
    queryKey: ['userProfile', userId],
    queryFn: () => chatApi.getProfileById(userId!),
    enabled: !!userId,
    staleTime: USER_PROFILE_STALE_TIME,
  });
}
