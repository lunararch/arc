package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.BadRequestException;

public class InvalidLobbyStateException extends BadRequestException {
    public InvalidLobbyStateException(String message) {
        super(message, "INVALID_LOBBY_STATE");
    }
}
