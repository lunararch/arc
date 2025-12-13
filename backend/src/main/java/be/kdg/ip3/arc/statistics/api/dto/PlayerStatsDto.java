package be.kdg.ip3.arc.statistics.api.dto;

import java.util.List;

public record PlayerStatsDto(
        String profileId,
        String username,
        String displayName,
        String avatarUrl,
        int totalWins,
        int totalLosses,
        int totalDraws,
        int totalGamesPlayed,
        double overallWinRate,
        int totalAchievements,
        int gamesWithActivity,
        List<GameStatsDto> gameStats
) {
    public static PlayerStatsDto of(String profileId, String username, String displayName, String avatarUrl,
                                     int totalWins, int totalLosses, int totalDraws, 
                                     int totalAchievements, int gamesWithActivity,
                                     List<GameStatsDto> gameStats) {
        int totalGamesPlayed = totalWins + totalLosses + totalDraws;
        double overallWinRate = totalGamesPlayed > 0 ? (double) totalWins / totalGamesPlayed * 100 : 0;
        return new PlayerStatsDto(
                profileId,
                username,
                displayName,
                avatarUrl,
                totalWins,
                totalLosses,
                totalDraws,
                totalGamesPlayed,
                Math.round(overallWinRate * 10) / 10.0,
                totalAchievements,
                gamesWithActivity,
                gameStats
        );
    }
}
