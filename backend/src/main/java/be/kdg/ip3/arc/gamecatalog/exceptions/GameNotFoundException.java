package be.kdg.ip3.arc.gamecatalog.exceptions;

public class GameNotFoundException extends RuntimeException {
    public GameNotFoundException(String message) {
        super(message);
    }

    public GameNotFoundException(String gameId, String fieldName) {
        super(String.format("Game not found with %s: %s", fieldName, gameId));
    }
}
