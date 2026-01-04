package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.ConflictException;

public class InviteAlreadyExistsException extends ConflictException {
    public InviteAlreadyExistsException(String message) {
        super(message, "INVITE_ALREADY_EXISTS");
    }
}
