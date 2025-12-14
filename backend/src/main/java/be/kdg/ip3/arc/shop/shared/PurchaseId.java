package be.kdg.ip3.arc.shop.shared;

import java.util.UUID;

public record PurchaseId(String id) {
    public PurchaseId {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Purchase ID cannot be null or blank");
        }
    }

    public static PurchaseId generate() {
        return new PurchaseId("purchase-" + UUID.randomUUID());
    }

    public static PurchaseId of(String id) {
        return new PurchaseId(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
