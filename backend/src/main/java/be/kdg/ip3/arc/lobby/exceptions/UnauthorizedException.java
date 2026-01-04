package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.ForbiddenException;

public class UnauthorizedException extends ForbiddenException {
    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED");
    }
}
