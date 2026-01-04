package be.kdg.ip3.arc.favorites.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class FavoriteNotFoundException extends NotFoundException {
    public FavoriteNotFoundException(String message) {
        super(message);
    }
}
