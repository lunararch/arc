// export interface ProfileDto {
//     id: string;
//     keycloakId: string;
//     username: string;
//     email: string;
//     displayName: string | null;
//     firstName: string | null;
//     lastName: string | null;
//     avatarUrl: string | null;
//     bio: string | null;
//     emailPublic?: boolean;
//     firstNamePublic?: boolean;
//     lastNamePublic?: boolean;
//     bioPublic?: boolean;
//     statisticsPublic?: boolean;
//     achievementsPublic?: boolean;
// }

export interface PublicProfileDto {
    id: string;
    username: string;
    displayName: string | null;
    avatarUrl: string | null;
    email: string | null;
    firstName: string | null;
    lastName: string | null;
    bio: string | null;
    canViewEmail: boolean;
    canViewFirstName: boolean;
    canViewLastName: boolean;
    canViewBio: boolean;
    canViewStatistics: boolean;
    canViewAchievements: boolean;
    isFriend: boolean;
    isOwnProfile: boolean;
}

export interface PrivacySettings {
    bioPublic: boolean;
    statisticsPublic: boolean;
    achievementsPublic: boolean;
}

// export interface UpdateProfileRequest {
//     displayName?: string;
//     avatarUrl?: string;
//     bio?: string;
// }
