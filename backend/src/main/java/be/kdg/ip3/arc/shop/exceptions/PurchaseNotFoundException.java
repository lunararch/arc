package be.kdg.ip3.arc.shop.exceptions;

import be.kdg.ip3.arc.shop.shared.PurchaseId;

public class PurchaseNotFoundException extends RuntimeException {
    public PurchaseNotFoundException(PurchaseId purchaseId) {
        super("Purchase not found: " + purchaseId);
    }

    public PurchaseNotFoundException(String type, String value) {
        super("Purchase not found by " + type + ": " + value);
    }
}
