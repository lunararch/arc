import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {friendsApi} from '../services/friendsApi';
import {FRIEND_REQUESTS_STALE_TIME, FRIENDS_STALE_TIME, FRIENDS_REFETCH_INTERVAL, FRIEND_REQUESTS_REFETCH_INTERVAL} from "../constants";

export const useFriends = () => {
    return useQuery({
        queryKey: ['friends'],
        queryFn: () => friendsApi.getFriends(),
        staleTime: FRIENDS_STALE_TIME,
        refetchInterval: FRIENDS_REFETCH_INTERVAL,
    });
};

export const usePendingRequests = () => {
    return useQuery({
        queryKey: ['friendRequests', 'pending'],
        queryFn: () => friendsApi.getPendingRequests(),
        staleTime: FRIEND_REQUESTS_STALE_TIME,
        refetchInterval: FRIEND_REQUESTS_REFETCH_INTERVAL,
    });
};

export const useSentRequests = () => {
    return useQuery({
        queryKey: ['friendRequests', 'sent'],
        queryFn: () => friendsApi.getSentRequests(),
        staleTime: FRIEND_REQUESTS_STALE_TIME,
        refetchInterval: FRIEND_REQUESTS_REFETCH_INTERVAL,
    });
};

export const useSendFriendRequest = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (addresseeId: string) => friendsApi.sendFriendRequest(addresseeId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friendRequests', 'sent']});
            queryClient.invalidateQueries({queryKey: ['friends']});
        },
    });
};

export const useSendFriendRequestByUsername = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (username: string) => friendsApi.sendFriendRequestByUsername(username),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friendRequests', 'sent']});
            queryClient.invalidateQueries({queryKey: ['friends']});
        },
    });
};

export const useAcceptFriendRequest = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (friendshipId: string) => friendsApi.acceptFriendRequest(friendshipId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friendRequests', 'pending']});
            queryClient.invalidateQueries({queryKey: ['friends']});
        },
    });
};

export const useDeclineFriendRequest = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (friendshipId: string) => friendsApi.declineFriendRequest(friendshipId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friendRequests', 'pending']});
        },
    });
};

export const useCancelFriendRequest = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (friendshipId: string) => friendsApi.cancelFriendRequest(friendshipId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friendRequests', 'sent']});
        },
    });
};

export const useRemoveFriend = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (friendshipId: string) => friendsApi.removeFriend(friendshipId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friends']});
        },
    });
};

export const useBlockUser = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (userId: string) => friendsApi.blockUser(userId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friends']});
            queryClient.invalidateQueries({queryKey: ['friendRequests']});
        },
    });
};

export const useUnblockUser = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (friendshipId: string) => friendsApi.unblockUser(friendshipId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: ['friends']});
        },
    });
};

export const useFriendshipStatus = (userId: string | undefined) => {
    return useQuery({
        queryKey: ['friendshipStatus', userId],
        queryFn: () => friendsApi.getFriendshipStatus(userId!),
        enabled: !!userId,
        staleTime: FRIEND_REQUESTS_STALE_TIME,
        retry: false,
    });
};

export const useAreFriends = (userId: string | undefined) => {
    return useQuery({
        queryKey: ['areFriends', userId],
        queryFn: () => friendsApi.checkAreFriends(userId!),
        enabled: !!userId,
        staleTime: FRIEND_REQUESTS_STALE_TIME,
    });
};
