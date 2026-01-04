package be.kdg.ip3.arc.gamecatalog.exceptions;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class GameNotFoundException extends NotFoundException {
    public GameNotFoundException(String message) {
        super(message);
    }

    public GameNotFoundException(GameId gameId, String fieldName) {
        super(String.format("Game not found with %s: %s", fieldName, gameId));
    }
}
