package be.kdg.ip3.arc.achievementstore.exceptions;

import be.kdg.ip3.arc.shared.exception.BadRequestException;

public class InsufficientCreditsException extends BadRequestException {

    private final int balance;
    private final int required;

    public InsufficientCreditsException(int balance, int required) {
        super("Insufficient credits. Balance: " + balance + ", Required: " + required, "INSUFFICIENT_CREDITS");
        this.balance = balance;
        this.required = required;
    }

    public int getBalance() {
        return balance;
    }

    public int getRequired() {
        return required;
    }
}
