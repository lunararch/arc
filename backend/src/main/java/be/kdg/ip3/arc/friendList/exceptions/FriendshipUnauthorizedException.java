package be.kdg.ip3.arc.friendList.exceptions;

import be.kdg.ip3.arc.shared.exception.ForbiddenException;

public class FriendshipUnauthorizedException extends ForbiddenException {
    public FriendshipUnauthorizedException(String message) {
        super(message, "FRIENDSHIP_UNAUTHORIZED");
    }
}
