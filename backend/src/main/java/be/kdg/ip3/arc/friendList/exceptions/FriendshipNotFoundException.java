package be.kdg.ip3.arc.friendList.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class FriendshipNotFoundException extends NotFoundException {
    public FriendshipNotFoundException(String message) {
        super(message);
    }
}
