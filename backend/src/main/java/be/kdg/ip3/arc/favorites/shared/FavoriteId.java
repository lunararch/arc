package be.kdg.ip3.arc.favorites.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record FavoriteId(String id) {

    public FavoriteId {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("FavoriteId cannot be null or blank");
        }
    }

    public static FavoriteId of(String id) {
        return new FavoriteId(id);
    }

    public static FavoriteId generate() {
        return new FavoriteId(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return id;
    }
}
