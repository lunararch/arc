package be.kdg.ip3.arc.statistics.api.dto;

public record GameStatsDto(
        String gameId,
        String gameName,
        String gameIconUrl,
        int wins,
        int losses,
        int draws,
        int totalGamesPlayed,
        double winRate,
        int achievementsUnlocked,
        int totalAchievements
) {
    public static GameStatsDto of(String gameId, String gameName, String gameIconUrl,
                                   int wins, int losses, int draws,
                                   int achievementsUnlocked, int totalAchievements) {
        int totalGamesPlayed = wins + losses + draws;
        double winRate = totalGamesPlayed > 0 ? (double) wins / totalGamesPlayed * 100 : 0;
        return new GameStatsDto(
                gameId,
                gameName,
                gameIconUrl,
                wins,
                losses,
                draws,
                totalGamesPlayed,
                Math.round(winRate * 10) / 10.0,
                achievementsUnlocked,
                totalAchievements
        );
    }
}
