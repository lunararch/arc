package be.kdg.ip3.arc.overlay.events;

public class OverlayClosedEvent extends OverlayEvent {
    
    public OverlayClosedEvent(String sessionId, String userId) {
        super(sessionId, userId);
    }
}
