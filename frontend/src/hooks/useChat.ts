import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { chatApi } from '../services/chatApi';
import type { ChatRoom, ChatMessage, CreateDirectChatRequest, CreateGroupChatRequest, CreateGameChatRequest, UserProfile } from '../types/chat';

export function useChatRooms() {
  return useQuery({
    queryKey: ['chatRooms'],
    queryFn: chatApi.getChatRooms,
    staleTime: 30000,
    refetchInterval: 30000,
  });
}

export function useChatRoom(roomId: string | undefined) {
  return useQuery({
    queryKey: ['chatRoom', roomId],
    queryFn: () => chatApi.getChatRoom(roomId!),
    enabled: !!roomId,
    staleTime: 10000,
  });
}

export function useChatRoomByGameSession(gameSessionId: string | undefined) {
  return useQuery({
    queryKey: ['chatRoom', 'game', gameSessionId],
    queryFn: () => chatApi.getChatRoomByGameSession(gameSessionId!),
    enabled: !!gameSessionId,
    staleTime: 10000,
    retry: false,
  });
}

export function useChatMessages(roomId: string | undefined, limit = 50, offset = 0) {
  return useQuery({
    queryKey: ['chatMessages', roomId, limit, offset],
    queryFn: () => chatApi.getMessages(roomId!, limit, offset),
    enabled: !!roomId,
    staleTime: 5000,
  });
}

export function useChatMessagesSince(roomId: string | undefined, since: string | undefined, enabled = true) {
  return useQuery({
    queryKey: ['chatMessagesSince', roomId, since],
    queryFn: () => chatApi.getMessagesSince(roomId!, since!),
    enabled: !!roomId && !!since && enabled,
    refetchInterval: 2000, // Poll every 2 seconds
    staleTime: 1000,
  });
}

export function useSearchUsers(query: string) {
  return useQuery({
    queryKey: ['userSearch', query],
    queryFn: () => chatApi.searchUsers(query, 10),
    enabled: query.length >= 2,
    staleTime: 30000,
  });
}

export function useUserProfile(userId: string | undefined) {
  return useQuery<UserProfile>({
    queryKey: ['userProfile', userId],
    queryFn: () => chatApi.getProfileById(userId!),
    enabled: !!userId,
    staleTime: 60000,
  });
}

export function useSendMessage() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ roomId, content }: { roomId: string; content: string }) =>
      chatApi.sendMessage(roomId, { content }),
    onSuccess: (newMessage: ChatMessage) => {
      queryClient.setQueryData<ChatMessage[]>(
        ['chatMessages', newMessage.chatRoomId, 50, 0],
        (old) => (old ? [...old, newMessage] : [newMessage])
      );
      queryClient.invalidateQueries({ queryKey: ['chatMessages', newMessage.chatRoomId] });
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}

export function useCreateDirectChat() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: CreateDirectChatRequest) =>
      chatApi.createOrGetDirectChat(request),
    onSuccess: (chatRoom: ChatRoom) => {
      queryClient.setQueryData(['chatRoom', chatRoom.id], chatRoom);
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}

export function useCreateGroupChat() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: CreateGroupChatRequest) =>
      chatApi.createGroupChatRoom(request),
    onSuccess: (chatRoom: ChatRoom) => {
      queryClient.setQueryData(['chatRoom', chatRoom.id], chatRoom);
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}

export function useCreateGameChat() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: CreateGameChatRequest) =>
      chatApi.createGameChatRoom(request),
    onSuccess: (chatRoom: ChatRoom) => {
      queryClient.setQueryData(['chatRoom', chatRoom.id], chatRoom);
      queryClient.setQueryData(['chatRoom', 'game', chatRoom.gameSessionId], chatRoom);
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}

export function useLeaveChatRoom() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (roomId: string) => chatApi.leaveChatRoom(roomId),
    onMutate: async (roomId) => {
      await queryClient.cancelQueries({ queryKey: ['chatRooms'] });
      
      const previousRooms = queryClient.getQueryData<ChatRoom[]>(['chatRooms']);
      
      queryClient.setQueryData<ChatRoom[]>(['chatRooms'], (old) =>
        old ? old.filter(room => room.id !== roomId) : []
      );
      
      return { previousRooms };
    },
    onError: (_err, _roomId, context) => {
      if (context?.previousRooms) {
        queryClient.setQueryData(['chatRooms'], context.previousRooms);
      }
    },
    onSettled: (_, __, roomId) => {
      queryClient.removeQueries({ queryKey: ['chatRoom', roomId] });
      queryClient.removeQueries({ queryKey: ['chatMessages', roomId] });
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}

export function useAddParticipant() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ roomId, userId }: { roomId: string; userId: string }) =>
      chatApi.addParticipant(roomId, { userId }),
    onSuccess: (chatRoom: ChatRoom) => {
      queryClient.setQueryData(['chatRoom', chatRoom.id], chatRoom);
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}

export function useRemoveParticipant() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ roomId, userId }: { roomId: string; userId: string }) =>
      chatApi.removeParticipant(roomId, userId),
    onSuccess: (chatRoom: ChatRoom) => {
      queryClient.setQueryData(['chatRoom', chatRoom.id], chatRoom);
      queryClient.invalidateQueries({ queryKey: ['chatRooms'] });
    },
  });
}
