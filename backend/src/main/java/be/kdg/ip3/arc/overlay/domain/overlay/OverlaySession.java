package be.kdg.ip3.arc.overlay.domain.overlay;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;


@Getter
@AggregateRoot
public class OverlaySession {
    private static final Logger log = LoggerFactory.getLogger(OverlaySession.class);

    private final OverlaySessionId sessionId;
    private final String userId;
    private String currentGameId;
    private String currentLobbyId;
    private OverlayState state;
    private final LocalDateTime createdAt;
    private LocalDateTime lastActivityAt;
    private boolean chatWindowOpen;
    private boolean friendsWindowOpen;
    private boolean gameInfoWindowOpen;
    private ZoneId userTimezone;

    public OverlaySession(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }

        this.sessionId = OverlaySessionId.generate();
        this.userId = userId;
        this.currentGameId = null;
        this.currentLobbyId = null;
        this.state = OverlayState.HIDDEN;
        this.createdAt = LocalDateTime.now();
        this.lastActivityAt = LocalDateTime.now();
        this.chatWindowOpen = false;
        this.friendsWindowOpen = false;
        this.gameInfoWindowOpen = false;
        this.userTimezone = ZoneId.systemDefault();
    }

    private OverlaySession(OverlaySessionId sessionId, String userId, String currentGameId,
                           String currentLobbyId, OverlayState state, LocalDateTime createdAt,
                           LocalDateTime lastActivityAt, boolean chatWindowOpen,
                           boolean friendsWindowOpen, boolean gameInfoWindowOpen,
                           ZoneId userTimezone) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.currentGameId = currentGameId;
        this.currentLobbyId = currentLobbyId;
        this.state = state;
        this.createdAt = createdAt;
        this.lastActivityAt = lastActivityAt;
        this.chatWindowOpen = chatWindowOpen;
        this.friendsWindowOpen = friendsWindowOpen;
        this.gameInfoWindowOpen = gameInfoWindowOpen;
        this.userTimezone = userTimezone != null ? userTimezone : ZoneId.systemDefault();
    }

    public static OverlaySession reconstruct(OverlaySessionId sessionId, String userId, String currentGameId,
                                              String currentLobbyId, OverlayState state, LocalDateTime createdAt,
                                              LocalDateTime lastActivityAt, boolean chatWindowOpen,
                                              boolean friendsWindowOpen, boolean gameInfoWindowOpen,
                                              ZoneId userTimezone) {
        return new OverlaySession(sessionId, userId, currentGameId, currentLobbyId, state,
                createdAt, lastActivityAt, chatWindowOpen, friendsWindowOpen, gameInfoWindowOpen, userTimezone);
    }

    public void open() {
        if (this.state == OverlayState.CLOSED) {
            throw new IllegalStateException("Cannot open a closed overlay session");
        }
        this.state = OverlayState.ACTIVE;
        this.lastActivityAt = LocalDateTime.now();
        log.info("Overlay opened for user {}", userId);
    }

    public void close() {
        this.state = OverlayState.HIDDEN;
        this.chatWindowOpen = false;
        this.friendsWindowOpen = false;
        this.gameInfoWindowOpen = false;
        this.lastActivityAt = LocalDateTime.now();
        log.info("Overlay closed for user {}", userId);
    }

    public void terminate() {
        this.state = OverlayState.CLOSED;
        this.chatWindowOpen = false;
        this.friendsWindowOpen = false;
        this.gameInfoWindowOpen = false;
        this.lastActivityAt = LocalDateTime.now();
        log.info("Overlay session terminated for user {}", userId);
    }

    public void putGameContext(String gameId, String lobbyId) {
        this.currentGameId = gameId;
        this.currentLobbyId = lobbyId;
        this.lastActivityAt = LocalDateTime.now();
        log.info("Game context set for overlay: gameId={}, lobbyId={}", gameId, lobbyId);
    }

    public void clearGameContext() {
        this.currentGameId = null;
        this.currentLobbyId = null;
        this.lastActivityAt = LocalDateTime.now();
        log.info("Game context cleared for overlay session {}", sessionId.id());
    }

    public void toggleChatWindow() {
        ensureOverlayIsActive();
        this.chatWindowOpen = !this.chatWindowOpen;
        this.lastActivityAt = LocalDateTime.now();
        log.debug("Chat window toggled to {} for session {}", chatWindowOpen, sessionId.id());
    }

    public void openChatWindow() {
        ensureOverlayIsActive();
        this.chatWindowOpen = true;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void closeChatWindow() {
        this.chatWindowOpen = false;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void toggleFriendsWindow() {
        ensureOverlayIsActive();
        this.friendsWindowOpen = !this.friendsWindowOpen;
        this.lastActivityAt = LocalDateTime.now();
        log.debug("Friends window toggled to {} for session {}", friendsWindowOpen, sessionId.id());
    }

    public void openFriendsWindow() {
        ensureOverlayIsActive();
        this.friendsWindowOpen = true;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void closeFriendsWindow() {
        this.friendsWindowOpen = false;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void toggleGameInfoWindow() {
        ensureOverlayIsActive();
        this.gameInfoWindowOpen = !this.gameInfoWindowOpen;
        this.lastActivityAt = LocalDateTime.now();
        log.debug("Game info window toggled to {} for session {}", gameInfoWindowOpen, sessionId.id());
    }

    public void openGameInfoWindow() {
        ensureOverlayIsActive();
        this.gameInfoWindowOpen = true;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void closeGameInfoWindow() {
        this.gameInfoWindowOpen = false;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void putUserTimezone(ZoneId timezone) {
        if (timezone == null) {
            throw new IllegalArgumentException("Timezone cannot be null");
        }
        this.userTimezone = timezone;
        this.lastActivityAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.state == OverlayState.ACTIVE;
    }

    public boolean isClosed() {
        return this.state == OverlayState.CLOSED;
    }

    public boolean isInGame() {
        return this.currentGameId != null;
    }

    public boolean hasOpenWindows() {
        return chatWindowOpen || friendsWindowOpen || gameInfoWindowOpen;
    }

    public void recordActivity() {
        this.lastActivityAt = LocalDateTime.now();
    }

    private void ensureOverlayIsActive() {
        if (this.state != OverlayState.ACTIVE) {
            throw new IllegalStateException("Overlay must be active to perform this action");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OverlaySession that = (OverlaySession) o;
        return Objects.equals(sessionId, that.sessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId);
    }
}
