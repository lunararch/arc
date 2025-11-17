import { useAuth } from '../context/AuthContext';

/**
 * Hook to get the current user ID that matches the backend JWT sub claim
 */
export function useCurrentUserId() {
  const { user, keycloak } = useAuth();
  
  // Use the same user ID that the backend gets from JWT (the 'sub' claim)
  return keycloak?.subject || user?.id || 'unknown';
}

/**
 * Hook to check if current user is the lobby host
 */
export function useIsHost(hostUserId: string | undefined) {
  const currentUserId = useCurrentUserId();
  return hostUserId === currentUserId;
}

/**
 * Hook to check if current user is a participant in the lobby
 */
export function useIsParticipant(participantIds: string[] | undefined) {
  const currentUserId = useCurrentUserId();
  return participantIds?.includes(currentUserId) ?? false;
}

/**
 * Hook to check if current user is ready
 */
export function useIsReady(readyParticipantIds: string[] | undefined) {
  const currentUserId = useCurrentUserId();
  return readyParticipantIds?.includes(currentUserId) ?? false;
}
