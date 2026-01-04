import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {lobbyInviteApi} from '../services/lobbyInviteApi';
import {INVITE_REFETCH_INTERVAL} from "../constants";

export function useMyPendingInvites() {
    return useQuery({
        queryKey: ['lobbyInvites', 'pending'],
        queryFn: () => lobbyInviteApi.getMyPendingInvites(),
        refetchInterval: INVITE_REFETCH_INTERVAL,
    });
}

export function usePendingInviteCount() {
    return useQuery({
        queryKey: ['lobbyInvites', 'count'],
        queryFn: () => lobbyInviteApi.getPendingInviteCount(),
        refetchInterval: INVITE_REFETCH_INTERVAL,
        select: (data) => data.count,
    });
}

export function useLobbyInvites(lobbyId: string) {
    return useQuery({
        queryKey: ['lobbyInvites', 'lobby', lobbyId],
        queryFn: () => lobbyInviteApi.getLobbyInvites(lobbyId),
        enabled: !!lobbyId,
        refetchInterval: INVITE_REFETCH_INTERVAL,
    });
}

export function useSendInvite(lobbyId: string) {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (inviteeId: string) => lobbyInviteApi.sendInvite(lobbyId, inviteeId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['lobbyInvites', 'lobby', lobbyId]});
        },
    });
}

export function useAcceptInvite(onSuccess?: (lobbyId: string) => void) {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (inviteId: string) => lobbyInviteApi.acceptInvite(inviteId),
        onSuccess: (lobby) => {
            queryClient.invalidateQueries({queryKey: ['lobbyInvites']});
            queryClient.invalidateQueries({queryKey: ['lobby', lobby.lobbyId]});
            queryClient.invalidateQueries({queryKey: ['lobbies']});
            if (onSuccess) {
                onSuccess(lobby.lobbyId);
            }
        },
    });
}

export function useDeclineInvite() {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (inviteId: string) => lobbyInviteApi.declineInvite(inviteId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['lobbyInvites']});
        },
    });
}

export function useCancelInvite(lobbyId: string) {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (inviteId: string) => lobbyInviteApi.cancelInvite(inviteId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['lobbyInvites', 'lobby', lobbyId]});
        },
    });
}
