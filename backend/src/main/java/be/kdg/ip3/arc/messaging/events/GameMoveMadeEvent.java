package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class GameMoveMadeEvent {
    private String gameId;
    private String gameType; //"tictactoe", "showcase", "external"
    private String userId;
    private Object move; //Game-specific move data
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public GameMoveMadeEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public GameMoveMadeEvent(String gameId, String gameType, String userId, Object move) {
        this.gameId = gameId;
        this.gameType = gameType;
        this.userId = userId;
        this.move = move;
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

    public Object getMove() {
        return move;
    }

    public void setMove(Object move) {
        this.move = move;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "GameMoveMadeEvent{" +
                "gameId='" + gameId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", userId='" + userId + '\'' +
                ", move=" + move +
                ", timestamp=" + timestamp +
                '}';
    }
}
