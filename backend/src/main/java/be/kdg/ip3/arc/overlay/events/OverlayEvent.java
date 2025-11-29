package be.kdg.ip3.arc.overlay.events;

import java.time.LocalDateTime;

public abstract class OverlayEvent {
    private final String sessionId;
    private final String userId;
    private final LocalDateTime occurredAt;

    protected OverlayEvent(String sessionId, String userId) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.occurredAt = LocalDateTime.now();
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
