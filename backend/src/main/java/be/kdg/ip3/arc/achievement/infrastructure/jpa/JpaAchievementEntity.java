package be.kdg.ip3.arc.achievement.infrastructure.jpa;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.achievement.shared.AchievementId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "achievements",
        uniqueConstraints = @UniqueConstraint(columnNames = {"profile_id", "game_id", "achievement_code"}))
@Getter
public class JpaAchievementEntity {

    @Id
    @Column(name = "achievement_id", nullable = false)
    private String achievementId;

    @Column(name = "profile_id", nullable = false)
    private String profileId;

    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "achievement_code", nullable = false)
    private String achievementCode;

    @Column(name = "description")
    private String description;

    @Column(name = "unlocked_at", nullable = false)
    private LocalDateTime unlockedAt;

    protected JpaAchievementEntity() {
    } //for JPA

    public JpaAchievementEntity(String achievementId, String profileId, String gameId,
                                String achievementCode, String description, LocalDateTime unlockedAt) {
        this.achievementId = achievementId;
        this.profileId = profileId;
        this.gameId = gameId;
        this.achievementCode = achievementCode;
        this.description = description;
        this.unlockedAt = unlockedAt;
    }

    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.getId().id(),
                achievement.getProfileId().id(),
                achievement.getGameId().id(),
                achievement.getAchievementCode(),
                achievement.getDescription(),
                achievement.getUnlockedAt().dateTime()
        );
    }

    public Achievement toDomain() {
        return Achievement.reconstruct(
                AchievementId.of(achievementId),
                ProfileId.of(profileId),
                GameId.of(gameId),
                achievementCode,
                description,
                ArcDateTime.of(unlockedAt)
        );
    }
}
