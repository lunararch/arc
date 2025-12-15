package be.kdg.ip3.arc.achievementstore.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record StorePurchaseId(String id) {

    public static StorePurchaseId generate() {
        return new StorePurchaseId(UUID.randomUUID().toString());
    }

    public static StorePurchaseId of(String id) {
        return new StorePurchaseId(id);
    }
}
