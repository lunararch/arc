package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class LobbyNotFoundException extends NotFoundException {
    public LobbyNotFoundException(String message) {
        super(message);
    }
    
    public LobbyNotFoundException(String lobbyId, Throwable cause) {
        super("Lobby with ID " + lobbyId + " not found");
    }
}
