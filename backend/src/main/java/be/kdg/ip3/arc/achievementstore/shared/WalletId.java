package be.kdg.ip3.arc.achievementstore.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record WalletId(String id) {

    public static WalletId generate() {
        return new WalletId(UUID.randomUUID().toString());
    }

    public static WalletId of(String id) {
        return new WalletId(id);
    }
}
