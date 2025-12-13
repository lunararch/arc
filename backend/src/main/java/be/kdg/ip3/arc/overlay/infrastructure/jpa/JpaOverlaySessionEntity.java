package be.kdg.ip3.arc.overlay.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlayState;
import be.kdg.ip3.arc.overlay.shared.OverlaySessionId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Getter
@Entity
@Table(name = "overlay_sessions")
public class JpaOverlaySessionEntity {

    @Id
    @Column(name = "session_id", length = 50)
    private String id;

    @Column(name = "user_id", nullable = false, unique = true)
    private String userId;

    @Column(name = "current_game_id")
    private String currentGameId;

    @Column(name = "current_lobby_id")
    private String currentLobbyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OverlayState state;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_activity_at", nullable = false)
    private LocalDateTime lastActivityAt;

    @Column(name = "chat_window_open", nullable = false)
    private boolean chatWindowOpen;

    @Column(name = "friends_window_open", nullable = false)
    private boolean friendsWindowOpen;

    @Column(name = "game_info_window_open", nullable = false)
    private boolean gameInfoWindowOpen;

    @Column(name = "user_timezone", length = 50)
    private String userTimezone;

    protected JpaOverlaySessionEntity() {
    } //for JPA

    public JpaOverlaySessionEntity(String id, String userId, String currentGameId, String currentLobbyId,
                                   OverlayState state, LocalDateTime createdAt, LocalDateTime lastActivityAt,
                                   boolean chatWindowOpen, boolean friendsWindowOpen, boolean gameInfoWindowOpen,
                                   String userTimezone) {
        this.id = id;
        this.userId = userId;
        this.currentGameId = currentGameId;
        this.currentLobbyId = currentLobbyId;
        this.state = state;
        this.createdAt = createdAt;
        this.lastActivityAt = lastActivityAt;
        this.chatWindowOpen = chatWindowOpen;
        this.friendsWindowOpen = friendsWindowOpen;
        this.gameInfoWindowOpen = gameInfoWindowOpen;
        this.userTimezone = userTimezone;
    }

    public static JpaOverlaySessionEntity fromDomain(OverlaySession session) {
        return new JpaOverlaySessionEntity(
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
                session.getUserTimezone().getId()
        );
    }

    public OverlaySession toDomain() {
        return OverlaySession.reconstruct(
                OverlaySessionId.of(this.id),
                ProfileId.of(this.userId),
                GameId.of(this.currentGameId),
                LobbyId.of(this.currentLobbyId),
                this.state,
                ArcDateTime.of(this.createdAt),
                ArcDateTime.of(this.lastActivityAt),
                this.chatWindowOpen,
                this.friendsWindowOpen,
                this.gameInfoWindowOpen,
                this.userTimezone != null ? ZoneId.of(this.userTimezone) : ZoneId.systemDefault()
        );
    }
}
