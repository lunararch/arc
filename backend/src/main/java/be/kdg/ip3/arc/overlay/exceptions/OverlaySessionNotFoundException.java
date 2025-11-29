package be.kdg.ip3.arc.overlay.exceptions;

public class OverlaySessionNotFoundException extends RuntimeException {
    
    public OverlaySessionNotFoundException(String message) {
        super(message);
    }

    public static OverlaySessionNotFoundException forSessionId(String sessionId) {
        return new OverlaySessionNotFoundException("Overlay session not found with ID: " + sessionId);
    }

    public static OverlaySessionNotFoundException forUserId(String userId) {
        return new OverlaySessionNotFoundException("No overlay session found for user: " + userId);
    }
}
