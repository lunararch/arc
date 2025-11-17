package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class GameEndedEvent {
    private String gameId;
    private String gameType; //"tictactoe", "showcase", "external"
    private String winnerId; //null for draw
    private String loserId;  //null for draw
    private String result;   //"win", "loss", "draw"
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public GameEndedEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public GameEndedEvent(String gameId, String gameType, String winnerId, String loserId, String result) {
        this.gameId = gameId;
        this.gameType = gameType;
        this.winnerId = winnerId;
        this.loserId = loserId;
        this.result = result;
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

    public String getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(String winnerId) {
        this.winnerId = winnerId;
    }

    public String getLoserId() {
        return loserId;
    }

    public void setLoserId(String loserId) {
        this.loserId = loserId;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "GameEndedEvent{" +
                "gameId='" + gameId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", winnerId='" + winnerId + '\'' +
                ", loserId='" + loserId + '\'' +
                ", result='" + result + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
