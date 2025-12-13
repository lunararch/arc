package be.kdg.ip3.arc.gamecatalog.exceptions;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;

public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String message) {
        super(message);
    }

    public GameNotFoundException(GameId gameId, String fieldName) {
        super(String.format("Game not found with %s: %s", fieldName, gameId));
    }
}
