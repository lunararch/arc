package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class PlayerJoinedEvent {
    private String gameId;
    private String gameType; //"tictactoe", "showcase", "external"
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

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getGameType() {
        return gameType;
    }

    public void setGameType(String gameType) {
        this.gameType = gameType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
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
