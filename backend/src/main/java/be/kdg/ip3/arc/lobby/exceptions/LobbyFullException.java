package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.ConflictException;

public class LobbyFullException extends ConflictException {
    public LobbyFullException(String message) {
        super(message, "LOBBY_FULL");
    }
}
