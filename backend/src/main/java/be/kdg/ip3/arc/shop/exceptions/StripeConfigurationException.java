package be.kdg.ip3.arc.shop.exceptions;

import be.kdg.ip3.arc.shared.exception.ServiceUnavailableException;

public class StripeConfigurationException extends ServiceUnavailableException {
    public StripeConfigurationException(String message) {
        super("Payment processing is not available");
    }
}
