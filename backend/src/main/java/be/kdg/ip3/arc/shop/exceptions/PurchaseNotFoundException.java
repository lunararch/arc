package be.kdg.ip3.arc.shop.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;
import be.kdg.ip3.arc.shop.shared.PurchaseId;

public class PurchaseNotFoundException extends NotFoundException {
    public PurchaseNotFoundException(PurchaseId purchaseId) {
        super("Purchase", purchaseId.toString());
    }

    public PurchaseNotFoundException(String type, String value) {
        super("Purchase not found by " + type + ": " + value);
    }
}
