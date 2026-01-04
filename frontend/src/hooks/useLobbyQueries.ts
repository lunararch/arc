import {useQuery} from '@tanstack/react-query';
import {lobbyApi} from '../services/lobbyApi';
import {LOBBY_DETAIL_REFETCH_INTERVAL, LOBBY_LIST_REFETCH_INTERVAL, LOBBY_LIST_STALE_TIME,} from '../constants';

export function useLobbies(gameId: string) {
  return useQuery({
    queryKey: ['lobbies', gameId],
    queryFn: async () => {
      return lobbyApi.getLobbiesForGame(gameId);
    },
    staleTime: LOBBY_LIST_STALE_TIME,
    refetchInterval: LOBBY_LIST_REFETCH_INTERVAL,
  });
}

export function useLobby(lobbyId: string, refetchInterval = LOBBY_DETAIL_REFETCH_INTERVAL) {
  return useQuery({
    queryKey: ['lobby', lobbyId],
    queryFn: () => lobbyApi.getLobby(lobbyId),
    refetchInterval,
    enabled: !!lobbyId,
  });
}
