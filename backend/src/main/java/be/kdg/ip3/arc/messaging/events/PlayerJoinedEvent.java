package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class PlayerJoinedEvent {
    private String gameId;
    private String gameType;
    private String userId;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public PlayerJoinedEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public PlayerJoinedEvent(String gameId, String gameType, String userId) {
        this.gameId = gameId;
        this.gameType = gameType;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
    }

    public void putGameId(String gameId) {
        this.gameId = gameId;
    }

    public void putGameType(String gameType) {
        this.gameType = gameType;
    }

    public void putUserId(String userId) {
        this.userId = userId;
    }

    public void putTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "PlayerJoinedEvent{" +
                "gameId='" + gameId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", userId='" + userId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
