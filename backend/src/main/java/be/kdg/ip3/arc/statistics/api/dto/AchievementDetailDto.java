package be.kdg.ip3.arc.statistics.api.dto;

import java.time.LocalDateTime;

public record AchievementDetailDto(
        String code,
        String name,
        String description,
        boolean unlocked,
        LocalDateTime unlockedAt
) {
    public static AchievementDetailDto unlocked(String code, String name, String description, LocalDateTime unlockedAt) {
        return new AchievementDetailDto(code, name, description, true, unlockedAt);
    }
    
    public static AchievementDetailDto locked(String code, String name, String description) {
        return new AchievementDetailDto(code, name, description, false, null);
    }
}
