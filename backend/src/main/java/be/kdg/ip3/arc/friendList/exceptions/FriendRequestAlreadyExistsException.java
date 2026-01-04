package be.kdg.ip3.arc.friendList.exceptions;

import be.kdg.ip3.arc.shared.exception.ConflictException;

public class FriendRequestAlreadyExistsException extends ConflictException {
    public FriendRequestAlreadyExistsException(String message) {
        super(message, "FRIEND_REQUEST_ALREADY_EXISTS");
    }
}
