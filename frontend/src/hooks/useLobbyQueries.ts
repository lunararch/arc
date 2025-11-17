import { useQuery } from '@tanstack/react-query';
import { lobbyApi } from '../services/lobbyApi';

/**
 * Hook to fetch all lobbies for a specific game
 */
export function useLobbies(gameId: string) {
  return useQuery({
    queryKey: ['lobbies', gameId],
    queryFn: () => lobbyApi.getLobbiesForGame(gameId),
    staleTime: 1000,
    refetchInterval: 5000,
  });
}

/**
 * Hook to fetch a specific lobby by ID with polling
 */
export function useLobby(lobbyId: string, refetchInterval = 2000) {
  return useQuery({
    queryKey: ['lobby', lobbyId],
    queryFn: () => lobbyApi.getLobby(lobbyId),
    refetchInterval,
    enabled: !!lobbyId,
  });
}
