package be.kdg.ip3.arc.shop.exceptions;

import be.kdg.ip3.arc.shared.exception.BadRequestException;

public class PaymentProcessingException extends BadRequestException {
    public PaymentProcessingException(String message) {
        super(message, "PAYMENT_PROCESSING_ERROR");
    }
}
