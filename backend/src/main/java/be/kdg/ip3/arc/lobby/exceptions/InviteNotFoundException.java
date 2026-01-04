package be.kdg.ip3.arc.lobby.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class InviteNotFoundException extends NotFoundException {
    public InviteNotFoundException(String message) {
        super(message);
    }
}
