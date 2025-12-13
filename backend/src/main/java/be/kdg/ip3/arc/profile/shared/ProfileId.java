package be.kdg.ip3.arc.profile.shared;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@ValueObject
public record ProfileId(String id) {

    public ProfileId {
        Assert.notNull(id, "ProfileId cannot be null");
    }

    public static ProfileId of(String value) {
        return new ProfileId(value);
    }

    public static ProfileId generate() {
        return new ProfileId("profile-" + UUID.randomUUID());
    }


    public static Set<ProfileId> filterHumanPlayers(Set<ProfileId> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            return Set.of();
        }
        return playerIds.stream()
                .filter(id -> new ProfileId(id.id()).isHumanPlayer())
                .collect(Collectors.toSet());
    }

    public boolean isHumanPlayer() {
        return !isAiPlayer();
    }

    public boolean isAiPlayer() {
        String upperValue = id.toUpperCase();
        return upperValue.equals("AI")
                || upperValue.startsWith("AI-")
                || upperValue.startsWith("AI_")
                || upperValue.contains("-AI-")
                || upperValue.endsWith("-AI");
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProfileId profileId = (ProfileId) o;
        return Objects.equals(id, profileId.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
