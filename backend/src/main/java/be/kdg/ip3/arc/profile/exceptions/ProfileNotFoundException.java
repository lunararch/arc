package be.kdg.ip3.arc.profile.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class ProfileNotFoundException extends NotFoundException {
    public ProfileNotFoundException(String message) {
        super(message);
    }
}
