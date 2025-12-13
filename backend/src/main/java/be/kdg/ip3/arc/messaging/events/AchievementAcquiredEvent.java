package be.kdg.ip3.arc.messaging.events;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
public class AchievementAcquiredEvent {
    private String playerId;
    private String achievementId;
    private String gameId;
    private String gameInstanceId;
    private String eventType;
    private LocalDateTime timestamp;

    protected AchievementAcquiredEvent() {
    } // for JPA

    public AchievementAcquiredEvent(String playerId, String achievementId, String gameId,
                                    String gameInstanceId, String eventType, LocalDateTime timestamp) {
        this.playerId = playerId;
        this.achievementId = achievementId;
        this.gameId = gameId;
        this.gameInstanceId = gameInstanceId;
        this.eventType = eventType;
        this.timestamp = timestamp;
    }
}
