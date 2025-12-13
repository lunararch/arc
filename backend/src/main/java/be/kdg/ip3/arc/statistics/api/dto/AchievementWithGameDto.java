package be.kdg.ip3.arc.statistics.api.dto;

import java.time.LocalDateTime;

public record AchievementWithGameDto(
        String achievementId,
        String achievementCode,
        String achievementName,
        String achievementDescription,
        String gameId,
        String gameName,
        String gameIconUrl,
        LocalDateTime unlockedAt
) {
}
