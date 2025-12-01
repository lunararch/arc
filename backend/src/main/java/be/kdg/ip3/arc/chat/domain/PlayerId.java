package be.kdg.ip3.arc.chat.domain;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public record PlayerId(String value) {

    private static final Set<String> AI_PATTERNS = Set.of("AI", "AI-", "AI_", "-AI-", "-AI");

    public PlayerId {
        Objects.requireNonNull(value, "Player ID cannot be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be blank");
        }
    }

    public boolean isAiPlayer() {
        String upperValue = value.toUpperCase();
        return upperValue.equals("AI")
                || upperValue.startsWith("AI-")
                || upperValue.startsWith("AI_")
                || upperValue.contains("-AI-")
                || upperValue.endsWith("-AI");
    }

    public boolean isHumanPlayer() {
        return !isAiPlayer();
    }

    public static Set<String> filterHumanPlayers(Set<String> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            return Set.of();
        }
        return playerIds.stream()
                .filter(id -> new PlayerId(id).isHumanPlayer())
                .collect(Collectors.toSet());
    }

    @Override
    public String toString() {
        return value;
    }
}
