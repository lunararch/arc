package be.kdg.ip3.arc.lobby.exceptions;

public class LobbyNotFoundException extends RuntimeException {
    public LobbyNotFoundException(String message) {
        super(message);
    }
    
    public LobbyNotFoundException(String lobbyId, Throwable cause) {
        super("Lobby with ID " + lobbyId + " not found", cause);
    }
}
