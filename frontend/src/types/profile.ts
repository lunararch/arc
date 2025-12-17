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

export interface NotificationSettings {
    enabled: boolean;
    gameNotifications: boolean;
    achievementNotifications: boolean;
    socialNotifications: boolean;
    chatNotifications: boolean;
    gameStarted: boolean;
    gameEnded: boolean;
    yourTurn: boolean;
    friendRequests: boolean;
    friendAccepted: boolean;
}

export interface UserSettings {
    id: string;
    profileId: string;
    bioPublic: boolean;
    statisticsPublic: boolean;
    achievementsPublic: boolean;
    notificationsEnabled: boolean;
    gameNotifications: boolean;
    achievementNotifications: boolean;
    socialNotifications: boolean;
    chatNotifications: boolean;
    notifyGameStarted: boolean;
    notifyGameEnded: boolean;
    notifyYourTurn: boolean;
    notifyFriendRequests: boolean;
    notifyFriendAccepted: boolean;
}

export const defaultUserSettings: Omit<UserSettings, 'id' | 'profileId'> = {
    bioPublic: true,
    statisticsPublic: true,
    achievementsPublic: true,
    notificationsEnabled: true,
    gameNotifications: true,
    achievementNotifications: true,
    socialNotifications: true,
    chatNotifications: true,
    notifyGameStarted: true,
    notifyGameEnded: true,
    notifyYourTurn: true,
    notifyFriendRequests: true,
    notifyFriendAccepted: true,
};
