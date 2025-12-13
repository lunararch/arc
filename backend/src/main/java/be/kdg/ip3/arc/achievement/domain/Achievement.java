package be.kdg.ip3.arc.achievement.domain;

import be.kdg.ip3.arc.achievement.shared.AchievementId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.Objects;

@Getter
@AggregateRoot
public class Achievement {

    private final AchievementId id;
    private final ProfileId profileId;
    private final GameId gameId;
    private final String achievementCode;
    private final String description;
    private final ArcDateTime unlockedAt;

    public Achievement(ProfileId profileId, GameId gameId, String achievementCode, String description) {
        if (profileId == null) {
            throw new IllegalArgumentException("ProfileId cannot be null");
        }
        if (gameId == null) {
            throw new IllegalArgumentException("GameId cannot be null");
        }
        if (achievementCode == null || achievementCode.isBlank()) {
            throw new IllegalArgumentException("Achievement code cannot be null or empty");
        }

        this.id = AchievementId.generate();
        this.profileId = profileId;
        this.gameId = gameId;
        this.achievementCode = achievementCode.trim().toUpperCase();
        this.description = description;
        this.unlockedAt = ArcDateTime.now();
    }

    private Achievement(AchievementId id, ProfileId profileId, GameId gameId,
                        String achievementCode, String description, ArcDateTime unlockedAt) {
        this.id = id;
        this.profileId = profileId;
        this.gameId = gameId;
        this.achievementCode = achievementCode;
        this.description = description;
        this.unlockedAt = unlockedAt;
    }

    public static Achievement reconstruct(AchievementId id, ProfileId profileId, GameId gameId,
                                          String achievementCode, String description, ArcDateTime unlockedAt) {
        return new Achievement(id, profileId, gameId, achievementCode, description, unlockedAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Achievement that = (Achievement) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Achievement{" +
                "id=" + id +
                ", profileId=" + profileId +
                ", gameId=" + gameId +
                ", achievementCode='" + achievementCode + '\'' +
                ", unlockedAt=" + unlockedAt +
                '}';
    }
}
