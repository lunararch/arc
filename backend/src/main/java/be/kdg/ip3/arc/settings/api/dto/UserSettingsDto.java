package be.kdg.ip3.arc.settings.api.dto;

import be.kdg.ip3.arc.settings.domain.UserSettings;

public record UserSettingsDto(
        String id,
        String profileId,
        boolean bioPublic,
        boolean statisticsPublic,
        boolean achievementsPublic,
        boolean notificationsEnabled,
        boolean gameNotifications,
        boolean achievementNotifications,
        boolean socialNotifications,
        boolean chatNotifications,
        boolean notifyGameStarted,
        boolean notifyGameEnded,
        boolean notifyYourTurn,
        boolean notifyFriendRequests,
        boolean notifyFriendAccepted
) {
    public static UserSettingsDto from(UserSettings settings) {
        return new UserSettingsDto(
                settings.getId().id(),
                settings.getProfileId().id(),
                settings.isBioPublic(),
                settings.isStatisticsPublic(),
                settings.isAchievementsPublic(),
                settings.isNotificationsEnabled(),
                settings.isGameNotifications(),
                settings.isAchievementNotifications(),
                settings.isSocialNotifications(),
                settings.isChatNotifications(),
                settings.isNotifyGameStarted(),
                settings.isNotifyGameEnded(),
                settings.isNotifyYourTurn(),
                settings.isNotifyFriendRequests(),
                settings.isNotifyFriendAccepted()
        );
    }
}
