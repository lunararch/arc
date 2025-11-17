package be.kdg.ip3.arc.lobby.exceptions;

public class InvalidLobbyStateException extends RuntimeException {
    public InvalidLobbyStateException(String message) {
        super(message);
    }
}
