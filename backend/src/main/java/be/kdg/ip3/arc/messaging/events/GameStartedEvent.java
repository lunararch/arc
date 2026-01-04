package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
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

    public void assignGameId(String gameId) {
        this.gameId = gameId;
    }

    public void assignGameType(String gameType) {
        this.gameType = gameType;
    }

    public void assignPlayerIds(List<String> playerIds) {
        this.playerIds = playerIds;
    }

    public void assignTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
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
