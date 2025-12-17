package be.kdg.ip3.arc.settings.infrastructure.jpa;

import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.settings.domain.UserSettings;
import be.kdg.ip3.arc.settings.shared.UserSettingsId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "user_settings")
public class JpaUserSettingsEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "profile_id", unique = true, nullable = false, length = 50)
    private String profileId;

    @Column(name = "bio_public", nullable = false)
    private boolean bioPublic = true;

    @Column(name = "statistics_public", nullable = false)
    private boolean statisticsPublic = true;

    @Column(name = "achievements_public", nullable = false)
    private boolean achievementsPublic = true;

    @Column(name = "notifications_enabled", nullable = false)
    private boolean notificationsEnabled = true;

    @Column(name = "game_notifications", nullable = false)
    private boolean gameNotifications = true;

    @Column(name = "achievement_notifications", nullable = false)
    private boolean achievementNotifications = true;

    @Column(name = "social_notifications", nullable = false)
    private boolean socialNotifications = true;

    @Column(name = "chat_notifications", nullable = false)
    private boolean chatNotifications = true;

    @Column(name = "notify_game_started", nullable = false)
    private boolean notifyGameStarted = true;

    @Column(name = "notify_game_ended", nullable = false)
    private boolean notifyGameEnded = true;

    @Column(name = "notify_your_turn", nullable = false)
    private boolean notifyYourTurn = true;

    @Column(name = "notify_friend_requests", nullable = false)
    private boolean notifyFriendRequests = true;

    @Column(name = "notify_friend_accepted", nullable = false)
    private boolean notifyFriendAccepted = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected JpaUserSettingsEntity() {} // for JPA

    public JpaUserSettingsEntity(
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
            boolean notifyFriendAccepted,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.profileId = profileId;
        this.bioPublic = bioPublic;
        this.statisticsPublic = statisticsPublic;
        this.achievementsPublic = achievementsPublic;
        this.notificationsEnabled = notificationsEnabled;
        this.gameNotifications = gameNotifications;
        this.achievementNotifications = achievementNotifications;
        this.socialNotifications = socialNotifications;
        this.chatNotifications = chatNotifications;
        this.notifyGameStarted = notifyGameStarted;
        this.notifyGameEnded = notifyGameEnded;
        this.notifyYourTurn = notifyYourTurn;
        this.notifyFriendRequests = notifyFriendRequests;
        this.notifyFriendAccepted = notifyFriendAccepted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static JpaUserSettingsEntity fromDomain(UserSettings settings) {
        return new JpaUserSettingsEntity(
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
                settings.isNotifyFriendAccepted(),
                settings.getCreatedAt().dateTime(),
                settings.getUpdatedAt().dateTime()
        );
    }

    public UserSettings toDomain() {
        return UserSettings.reconstruct(
                UserSettingsId.of(id),
                ProfileId.of(profileId),
                bioPublic,
                statisticsPublic,
                achievementsPublic,
                notificationsEnabled,
                gameNotifications,
                achievementNotifications,
                socialNotifications,
                chatNotifications,
                notifyGameStarted,
                notifyGameEnded,
                notifyYourTurn,
                notifyFriendRequests,
                notifyFriendAccepted,
                ArcDateTime.of(createdAt),
                ArcDateTime.of(updatedAt)
        );
    }
}
