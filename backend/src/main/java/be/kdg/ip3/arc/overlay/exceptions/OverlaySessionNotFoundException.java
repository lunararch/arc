package be.kdg.ip3.arc.overlay.exceptions;

import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class OverlaySessionNotFoundException extends NotFoundException {
    
    public OverlaySessionNotFoundException(String message) {
        super(message);
    }

    public static OverlaySessionNotFoundException forSessionId(LobbyId sessionId) {
        return new OverlaySessionNotFoundException("Overlay session not found with ID: " + sessionId);
    }

    public static OverlaySessionNotFoundException forUserId(ProfileId userId) {
        return new OverlaySessionNotFoundException("No overlay session found for user: " + userId);
    }
}
