package be.kdg.ip3.arc.achievement.api.dto;

import be.kdg.ip3.arc.achievement.domain.Achievement;

import java.time.LocalDateTime;

public record AchievementDto(
        String achievementId,
        String profileId,
        String gameId,
        String achievementCode,
        String description,
        LocalDateTime unlockedAt
) {
    public static AchievementDto from(Achievement achievement) {
        return new AchievementDto(
                achievement.getId().id(),
                achievement.getProfileId().id(),
                achievement.getGameId().id(),
                achievement.getAchievementCode(),
                achievement.getDescription(),
                achievement.getUnlockedAt().dateTime()
        );
    }
}
