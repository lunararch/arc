package be.kdg.ip3.arc.overlay.events;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public abstract class OverlayEvent {
    private final String sessionId;
    private final String userId;
    private final LocalDateTime occurredAt;

    protected OverlayEvent(String sessionId, String userId) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.occurredAt = LocalDateTime.now();
    }

}
