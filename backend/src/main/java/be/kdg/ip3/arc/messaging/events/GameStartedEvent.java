package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

public class GameStartedEvent {
    private String gameId;
    private String gameType;
    private List<String> playerIds;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public GameStartedEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public GameStartedEvent(String gameId, String gameType, List<String> playerIds) {
        this.gameId = gameId;
        this.gameType = gameType;
        this.playerIds = playerIds;
        this.timestamp = LocalDateTime.now();
    }

    public String getGameId() {
        return gameId;
    }
    public String getGameType() {
        return gameType;
    }

    public List<String> getPlayerIds() {
        return playerIds;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "GameStartedEvent{" +
                "gameId='" + gameId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", playerIds=" + playerIds +
                ", timestamp=" + timestamp +
                '}';
    }
}
