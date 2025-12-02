export type FriendshipStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED' | 'BLOCKED';

export interface FriendshipDto {
    id: string;
    requesterId: string;
    addresseeId: string;
    status: FriendshipStatus;
    createdAt: string;
    updatedAt: string;
}

export interface ProfileDto {
    id: string;
    keycloakId: string;
    username: string;
    email: string;
    displayName: string | null;
    firstName: string | null;
    lastName: string | null;
    avatarUrl: string | null;
    bio: string | null;
}

export interface FriendWithProfile {
    friendshipId: string;
    status: FriendshipStatus;
    friend: ProfileDto;
    createdAt: string;
}

export interface FriendRequest {
    friendshipId: string;
    requester: ProfileDto;
    createdAt: string;
}

export interface SentFriendRequest {
    friendshipId: string;
    addressee: ProfileDto;
    createdAt: string;
}

export interface SendFriendRequestDto {
    addresseeId: string;
}

export interface SendFriendRequestByUsernameDto {
    username: string;
}

export interface BlockUserDto {
    userId: string;
}
