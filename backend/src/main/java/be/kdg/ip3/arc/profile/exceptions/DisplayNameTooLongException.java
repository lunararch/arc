package be.kdg.ip3.arc.profile.exceptions;

public class DisplayNameTooLongException extends IllegalArgumentException {
    public DisplayNameTooLongException(String message) {
        super(message);
    }
}
