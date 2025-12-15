package be.kdg.ip3.arc.achievementstore.exceptions;

public class InsufficientCreditsException extends RuntimeException {

    private final int balance;
    private final int required;

    public InsufficientCreditsException(int balance, int required) {
        super("Insufficient credits. Balance: " + balance + ", Required: " + required);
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
