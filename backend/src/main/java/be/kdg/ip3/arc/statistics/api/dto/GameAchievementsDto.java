package be.kdg.ip3.arc.statistics.api.dto;

import java.util.List;

public record GameAchievementsDto(
        String gameId,
        String gameName,
        String gameIconUrl,
        int unlockedCount,
        int totalCount,
        double progressPercent,
        List<AchievementDetailDto> achievements
) {
    public static GameAchievementsDto of(String gameId, String gameName, String gameIconUrl,
                                          List<AchievementDetailDto> achievements, int totalCount) {
        int unlockedCount = (int) achievements.stream().filter(AchievementDetailDto::unlocked).count();
        double progressPercent = totalCount > 0 ? (double) unlockedCount / totalCount * 100 : 0;
        return new GameAchievementsDto(
                gameId,
                gameName,
                gameIconUrl,
                unlockedCount,
                totalCount,
                Math.round(progressPercent * 10) / 10.0,
                achievements
        );
    }
}
