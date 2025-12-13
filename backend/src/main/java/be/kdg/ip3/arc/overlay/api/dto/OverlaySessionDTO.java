package be.kdg.ip3.arc.overlay.api.dto;

import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlayState;

import java.time.LocalDateTime;

public record OverlaySessionDTO(
        String sessionId,
        String userId,
        String currentGameId,
        String currentLobbyId,
        OverlayState state,
        LocalDateTime createdAt,
        LocalDateTime lastActivityAt,
        boolean chatWindowOpen,
        boolean friendsWindowOpen,
        boolean gameInfoWindowOpen,
        String userTimezone,
        boolean isInGame,
        boolean hasOpenWindows
) {
    public static OverlaySessionDTO from(OverlaySession session) {
        return new OverlaySessionDTO(
                session.getSessionId().id(),
                session.getUserId().id(),
                session.getCurrentGameId().id(),
                session.getCurrentLobbyId().id(),
                session.getState(),
                session.getCreatedAt().dateTime(),
                session.getLastActivityAt().dateTime(),
                session.isChatWindowOpen(),
                session.isFriendsWindowOpen(),
                session.isGameInfoWindowOpen(),
                session.getUserTimezone().getId(),
                session.isInGame(),
                session.hasOpenWindows()
        );
    }
}
