package be.kdg.ip3.arc.gamecatalog.exceptions;

import be.kdg.ip3.arc.shared.exception.ConflictException;

public class GameAlreadyExistsException extends ConflictException {
    public GameAlreadyExistsException(String gameName) {
        super(String.format("Game with name '%s' is already registered", gameName), "GAME_ALREADY_EXISTS");
    }
}
