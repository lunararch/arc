package be.kdg.ip3.arc.friendList.exceptions;

import be.kdg.ip3.arc.shared.exception.BadRequestException;

public class InvalidFriendshipOperationException extends BadRequestException {
    public InvalidFriendshipOperationException(String message) {
        super(message, "INVALID_FRIENDSHIP_OPERATION");
    }
}
