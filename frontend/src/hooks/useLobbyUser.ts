import {useProfile} from './useProfile';


export function useCurrentUserId() {
    const {data: profile} = useProfile();

    return profile?.id || 'unknown';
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
