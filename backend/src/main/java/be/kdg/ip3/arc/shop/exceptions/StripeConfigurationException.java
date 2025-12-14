package be.kdg.ip3.arc.shop.exceptions;

public class StripeConfigurationException extends RuntimeException {
    public StripeConfigurationException(String message) {
        super(message);
    }
}
