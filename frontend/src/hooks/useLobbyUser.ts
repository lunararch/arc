import { useAuth } from '../context/AuthContext';


export function useCurrentUserId() {
  const { user, keycloak } = useAuth();
  
  return keycloak?.subject || user?.id || 'unknown';
}

export function useIsHost(hostUserId: string | undefined) {
  const currentUserId = useCurrentUserId();
  return hostUserId === currentUserId;
}

export function useIsParticipant(participantIds: string[] | undefined) {
  const currentUserId = useCurrentUserId();
  return participantIds?.includes(currentUserId) ?? false;
}

export function useIsReady(readyParticipantIds: string[] | undefined) {
  const currentUserId = useCurrentUserId();
  return readyParticipantIds?.includes(currentUserId) ?? false;
}
