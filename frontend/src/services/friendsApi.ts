import {apiCall} from './api';
import type {FriendRequest, FriendshipDto, FriendWithProfile, SentFriendRequest,} from '../types/friends';

export const friendsApi = {
    getFriends: () => {
        return apiCall<FriendWithProfile[]>('/friends');
    },

    getPendingRequests: () => {
        return apiCall<FriendRequest[]>('/friends/requests/received');
    },

    getSentRequests: () => {
        return apiCall<SentFriendRequest[]>('/friends/requests/sent');
    },

    sendFriendRequest: (addresseeId: string) => {
        return apiCall<FriendshipDto>('/friends/request', {
            method: 'POST',
            body: JSON.stringify({addresseeId}),
        });
    },

    sendFriendRequestByUsername: (username: string) => {
        return apiCall<FriendshipDto>('/friends/request/username', {
            method: 'POST',
            body: JSON.stringify({username}),
        });
    },

    acceptFriendRequest: (friendshipId: string) => {
        return apiCall<FriendshipDto>(`/friends/requests/${friendshipId}/accept`, {
            method: 'POST',
        });
    },

    declineFriendRequest: (friendshipId: string) => {
        return apiCall<FriendshipDto>(`/friends/requests/${friendshipId}/decline`, {
            method: 'POST',
        });
    },

    cancelFriendRequest: (friendshipId: string) => {
        return apiCall<void>(`/friends/requests/${friendshipId}`, {
            method: 'DELETE',
        });
    },

    removeFriend: (friendshipId: string) => {
        return apiCall<void>(`/friends/${friendshipId}`, {
            method: 'DELETE',
        });
    },

    blockUser: (userId: string) => {
        return apiCall<FriendshipDto>('/friends/block', {
            method: 'POST',
            body: JSON.stringify({userId}),
        });
    },

    unblockUser: (friendshipId: string) => {
        return apiCall<void>(`/friends/block/${friendshipId}`, {
            method: 'DELETE',
        });
    },

    getFriendshipStatus: (userId: string) => {
        return apiCall<FriendshipDto>(`/friends/status/${userId}`);
    },

    checkAreFriends: (userId: string) => {
        return apiCall<boolean>(`/friends/check/${userId}`);
    },
};
