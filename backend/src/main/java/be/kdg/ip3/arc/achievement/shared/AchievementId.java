package be.kdg.ip3.arc.achievement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record AchievementId(String id) {

    public AchievementId {
        Objects.requireNonNull(id, "Achievement ID cannot be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("Achievement ID cannot be blank");
        }
    }

    public static AchievementId generate() {
        return new AchievementId(UUID.randomUUID().toString());
    }

    public static AchievementId of(String id) {
        return new AchievementId(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
