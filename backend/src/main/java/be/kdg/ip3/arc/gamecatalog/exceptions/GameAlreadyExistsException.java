package be.kdg.ip3.arc.gamecatalog.exceptions;

public class GameAlreadyExistsException extends RuntimeException {
    public GameAlreadyExistsException(String gameName) {
        super(String.format("Game with name '%s' is already registered", gameName));
    }
}
