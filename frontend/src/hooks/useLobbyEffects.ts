import { useEffect } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { lobbyApi } from '../services/lobbyApi';
import { LobbyStatus } from '../types/lobby';

/**
 * Hook to automatically check for auto-start conditions
 * Runs every 3 seconds while lobby is in WAITING or FULL status
 */
export function useAutoStartCheck(lobbyId: string | null, status: LobbyStatus | undefined) {
  const queryClient = useQueryClient();

  useEffect(() => {
    if (!lobbyId) return;
    if (status !== LobbyStatus.WAITING && status !== LobbyStatus.FULL) return;

    const interval = setInterval(async () => {
      try {
        await lobbyApi.checkAutoStart(lobbyId);
        queryClient.invalidateQueries({ queryKey: ['lobby', lobbyId] });
      } catch (error) {
        console.error('Error checking auto-start:', error);
      }
    }, 3000);

    return () => clearInterval(interval);
  }, [lobbyId, status, queryClient]);
}

/**
 * Hook to stop polling when game starts or completes
 */
export function useStopPollingOnGameStart(
  status: LobbyStatus | undefined,
  onStop: (shouldStop: boolean) => void
) {
  useEffect(() => {
    if (status === LobbyStatus.IN_PROGRESS || status === LobbyStatus.COMPLETED) {
      onStop(true);
    }
  }, [status, onStop]);
}
