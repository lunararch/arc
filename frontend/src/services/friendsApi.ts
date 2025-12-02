import {apiCall} from './api';
import type {FriendRequest, FriendshipDto, FriendWithProfile, SentFriendRequest,} from '../types/friends';

export const friendsApi = {
    getFriends: () =>
        apiCall<FriendWithProfile[]>('/friends'),

    getPendingRequests: () =>
        apiCall<FriendRequest[]>('/friends/requests/received'),

    getSentRequests: () =>
        apiCall<SentFriendRequest[]>('/friends/requests/sent'),

    sendFriendRequest: (addresseeId: string) =>
        apiCall<FriendshipDto>('/friends/request', {
            method: 'POST',
            body: JSON.stringify({addresseeId}),
        }),

    sendFriendRequestByUsername: (username: string) =>
        apiCall<FriendshipDto>('/friends/request/username', {
            method: 'POST',
            body: JSON.stringify({username}),
        }),

    acceptFriendRequest: (friendshipId: string) =>
        apiCall<FriendshipDto>(`/friends/requests/${friendshipId}/accept`, {
            method: 'POST',
        }),

    declineFriendRequest: (friendshipId: string) =>
        apiCall<FriendshipDto>(`/friends/requests/${friendshipId}/decline`, {
            method: 'POST',
        }),

    cancelFriendRequest: (friendshipId: string) =>
        apiCall<void>(`/friends/requests/${friendshipId}`, {
            method: 'DELETE',
        }),

    removeFriend: (friendshipId: string) =>
        apiCall<void>(`/friends/${friendshipId}`, {
            method: 'DELETE',
        }),

    blockUser: (userId: string) =>
        apiCall<FriendshipDto>('/friends/block', {
            method: 'POST',
            body: JSON.stringify({userId}),
        }),

    unblockUser: (friendshipId: string) =>
        apiCall<void>(`/friends/block/${friendshipId}`, {
            method: 'DELETE',
        }),

    getFriendshipStatus: (userId: string) =>
        apiCall<FriendshipDto>(`/friends/status/${userId}`),

    checkAreFriends: (userId: string) =>
        apiCall<boolean>(`/friends/check/${userId}`),
};
