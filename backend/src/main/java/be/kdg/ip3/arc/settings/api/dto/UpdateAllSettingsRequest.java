package be.kdg.ip3.arc.settings.api.dto;

public record UpdateAllSettingsRequest(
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
}
