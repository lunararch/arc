package be.kdg.ip3.arc.achievementstore.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record CreditTransactionId(String id) {

    public static CreditTransactionId generate() {
        return new CreditTransactionId(UUID.randomUUID().toString());
    }

    public static CreditTransactionId of(String id) {
        return new CreditTransactionId(id);
    }
}
