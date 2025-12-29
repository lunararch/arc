package be.kdg.ip3.arc.favorites.exceptions;

public class GameAlreadyFavoritedException extends RuntimeException {
    public GameAlreadyFavoritedException(String message) {
        super(message);
    }
}
