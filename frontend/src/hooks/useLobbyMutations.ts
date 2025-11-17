import { useMutation, useQueryClient } from '@tanstack/react-query';
import { lobbyApi } from '../services/lobbyApi';
import type { CreateLobbyRequest } from '../types/lobby';

/**
 * Hook to create a new lobby
 */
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

/**
 * Hook to join a lobby
 */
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

/**
 * Hook to leave a lobby
 */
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

/**
 * Hook to set ready status
 */
export function useSetReady(lobbyId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (ready: boolean) => lobbyApi.setReady(lobbyId, ready),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
    },
  });
}

/**
 * Hook to start a game
 */
export function useStartGame(lobbyId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => lobbyApi.startGame(lobbyId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
    },
  });
}

/**
 * Hook to delete a lobby
 */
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
