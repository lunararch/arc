package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.BadRequestException;

public class NotFriendsException extends BadRequestException {
    public NotFriendsException(String message) {
        super(message, "NOT_FRIENDS");
    }
}
