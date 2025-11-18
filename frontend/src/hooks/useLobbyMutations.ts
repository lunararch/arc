import { useMutation, useQueryClient } from '@tanstack/react-query';
import { lobbyApi } from '../services/lobbyApi';
import type { CreateLobbyRequest } from '../types/lobby';


export function useCreateLobby(gameId: string, onSuccess?: (lobbyId: string) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: CreateLobbyRequest) => lobbyApi.createLobby(request),
    onSuccess: (newLobby) => {
      queryClient.invalidateQueries({ queryKey: ['lobbies', gameId] });
      if (onSuccess) {
        onSuccess(newLobby.lobbyId);
      }
    },
  });
}

export function useJoinLobby(gameId: string, onSuccess?: (lobbyId: string) => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (lobbyId: string) => lobbyApi.joinLobby(lobbyId),
    onSuccess: (_, lobbyId) => {
      queryClient.invalidateQueries({ queryKey: ['lobbies', gameId] });
      queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
      if (onSuccess) {
        onSuccess(lobbyId);
      }
    },
  });
}

export function useLeaveLobby(onSuccess?: () => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (lobbyId: string) => lobbyApi.leaveLobby(lobbyId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['lobbies'] });
      if (onSuccess) {
        onSuccess();
      }
    },
  });
}

export function useSetReady(lobbyId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (ready: boolean) => lobbyApi.setReady(lobbyId, ready),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
    },
  });
}

export function useStartGame(lobbyId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => lobbyApi.startGame(lobbyId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
    },
  });
}

export function useDeleteLobby(onSuccess?: () => void) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (lobbyId: string) => lobbyApi.deleteLobby(lobbyId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['lobbies'] });
      if (onSuccess) {
        onSuccess();
      }
    },
  });
}
