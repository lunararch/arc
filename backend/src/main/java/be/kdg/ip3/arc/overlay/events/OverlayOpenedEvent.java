package be.kdg.ip3.arc.overlay.events;

public class OverlayOpenedEvent extends OverlayEvent {
    
    public OverlayOpenedEvent(String sessionId, String userId) {
        super(sessionId, userId);
    }
}
