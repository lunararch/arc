package be.kdg.ip3.arc.favorites.exceptions;

import be.kdg.ip3.arc.shared.exception.ConflictException;

public class GameAlreadyFavoritedException extends ConflictException {
    public GameAlreadyFavoritedException(String message) {
        super(message, "GAME_ALREADY_FAVORITED");
    }
}
