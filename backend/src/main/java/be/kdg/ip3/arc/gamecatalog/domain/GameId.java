package be.kdg.ip3.arc.gamecatalog.domain;

import java.util.UUID;

public record GameId(String value) {
    public GameId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Game ID cannot be null or blank");
        }
    }

    public static GameId generate() {
        return new GameId(UUID.randomUUID().toString());
    }

    public static GameId of(String id) {
        return new GameId(id);
    }

    @Override
    public String toString() {
        return value;
    }
}
