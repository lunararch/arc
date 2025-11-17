package be.kdg.ip3.arc.lobby.exceptions;

public class LobbyFullException extends RuntimeException {
    public LobbyFullException(String message) {
        super(message);
    }
}
