package be.kdg.ip3.arc.achievement.api.dto;

public record UnlockAchievementRequest(
        String playerId,
        String achievementId,
        String gameId,
        String gameInstanceId
) {
}
