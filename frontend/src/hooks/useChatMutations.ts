import { useMutation, useQueryClient } from '@tanstack/react-query';
import { chatApi } from '../services/chatApi';
import type { ChatRoom, ChatMessage, CreateDirectChatRequest, CreateGroupChatRequest, CreateGameChatRequest } from '../types/chat';
import { DEFAULT_MESSAGE_LIMIT } from '../constants';

export function useSendMessage() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ roomId, content }: { roomId: string; content: string }) =>
      chatApi.sendMessage(roomId, { content }),
    onSuccess: (newMessage: ChatMessage) => {
      queryClient.setQueryData<ChatMessage[]>(
        ['chatMessages', newMessage.chatRoomId, DEFAULT_MESSAGE_LIMIT, 0],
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
