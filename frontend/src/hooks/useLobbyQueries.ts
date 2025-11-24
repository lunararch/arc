import { useQuery } from '@tanstack/react-query';
import { lobbyApi } from '../services/lobbyApi';


export function useLobbies(gameId: string) {
  return useQuery({
    queryKey: ['lobbies', gameId],
    queryFn: async () => {
      return lobbyApi.getLobbiesForGame(gameId);
    },
    staleTime: 1000,
    refetchInterval: 5000,
  });
}

export function useLobby(lobbyId: string, refetchInterval = 2000) {
  return useQuery({
    queryKey: ['lobby', lobbyId],
    queryFn: () => lobbyApi.getLobby(lobbyId),
    refetchInterval,
    enabled: !!lobbyId,
  });
}
