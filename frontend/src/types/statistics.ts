export interface GameStats {
    gameId: string;
    gameName: string;
    gameIconUrl: string | null;
    wins: number;
    losses: number;
    draws: number;
    totalGamesPlayed: number;
    winRate: number;
    achievementsUnlocked: number;
    totalAchievements: number;
}

export interface PlayerStats {
    profileId: string;
    username: string;
    displayName: string;
    avatarUrl: string | null;
    totalWins: number;
    totalLosses: number;
    totalDraws: number;
    totalGamesPlayed: number;
    overallWinRate: number;
    totalAchievements: number;
    gamesWithActivity: number;
    gameStats: GameStats[];
}

export interface AchievementDetail {
    code: string;
    name: string;
    description: string;
    unlocked: boolean;
    unlockedAt: string | null;
}

export interface GameAchievements {
    gameId: string;
    gameName: string;
    gameIconUrl: string | null;
    unlockedCount: number;
    totalCount: number;
    progressPercent: number;
    achievements: AchievementDetail[];
}

export interface AchievementWithGame {
    achievementId: string;
    achievementCode: string;
    achievementName: string;
    achievementDescription: string | null;
    gameId: string;
    gameName: string;
    gameIconUrl: string | null;
    unlockedAt: string;
}
