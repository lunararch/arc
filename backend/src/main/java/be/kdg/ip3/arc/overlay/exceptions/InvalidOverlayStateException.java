package be.kdg.ip3.arc.overlay.exceptions;

import be.kdg.ip3.arc.shared.exception.ConflictException;

public class InvalidOverlayStateException extends ConflictException {
    
    public InvalidOverlayStateException(String message) {
        super(message, "INVALID_OVERLAY_STATE");
    }
}
