package be.kdg.ip3.arc.achievementstore.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record StoreItemId(String id) {

    public static StoreItemId generate() {
        return new StoreItemId(UUID.randomUUID().toString());
    }

    public static StoreItemId of(String id) {
        return new StoreItemId(id);
    }
}
