package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

public class GameStartedEvent {
    private String gameId;
    private String gameType; //"tictactoe", "showcase", "external"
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

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getGameType() {
        return gameType;
    }

    public void setGameType(String gameType) {
        this.gameType = gameType;
    }

    public List<String> getPlayerIds() {
        return playerIds;
    }

    public void setPlayerIds(List<String> playerIds) {
        this.playerIds = playerIds;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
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
