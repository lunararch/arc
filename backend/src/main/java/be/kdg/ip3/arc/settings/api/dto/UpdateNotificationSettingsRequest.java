package be.kdg.ip3.arc.settings.api.dto;

public record UpdateNotificationSettingsRequest(
        boolean enabled,
        boolean gameNotifications,
        boolean achievementNotifications,
        boolean socialNotifications,
        boolean chatNotifications,
        boolean gameStarted,
        boolean gameEnded,
        boolean yourTurn,
        boolean friendRequests,
        boolean friendAccepted
) {
}
