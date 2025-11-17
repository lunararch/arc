package be.kdg.ip3.arc.gamecatalog.domain;

import java.util.UUID;

public record GameId(UUID value) {
    public GameId {
        if (value == null) {
            throw new IllegalArgumentException("Game ID cannot be null");
        }
    }

    public static GameId generate() {
        return new GameId(UUID.randomUUID());
    }

    public static GameId of(String id) {
        return new GameId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
