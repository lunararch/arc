package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class GameEndedEvent {
    private String gameId;
    private String gameType;
    private String winnerId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime timestamp;

    private String result;
    @JsonProperty("loserId")
    @Getter(AccessLevel.NONE)
    private Object loserIdRaw;

    public GameEndedEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public GameEndedEvent(String gameId, String gameType, String winnerId, String loserId, String result) {
        this.gameId = gameId;
        this.gameType = gameType;
        this.winnerId = winnerId;
        this.loserIdRaw = loserId;
        this.result = result;
        this.timestamp = LocalDateTime.now();
    }

    @JsonIgnore
    public String getLoserId() {
        if (loserIdRaw instanceof String) {
            return (String) loserIdRaw;
        } else if (loserIdRaw instanceof List && !((List<?>) loserIdRaw).isEmpty()) {
            return ((List<?>) loserIdRaw).get(0).toString();
        }
        return null;
    }

    @JsonIgnore
    public List<String> getLoserIds() {
        if (loserIdRaw instanceof List) {
            return (List<String>) loserIdRaw;
        } else if (loserIdRaw instanceof String) {
            return List.of((String) loserIdRaw);
        }
        return List.of();
    }


    @Override
    public String toString() {
        return "GameEndedEvent{" +
                "gameId='" + gameId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", winnerId='" + winnerId + '\'' +
                ", result='" + result + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
