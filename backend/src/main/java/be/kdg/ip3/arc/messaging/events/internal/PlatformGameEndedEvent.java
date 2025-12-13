package be.kdg.ip3.arc.messaging.events.internal;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;


@Getter
public class PlatformGameEndedEvent extends ApplicationEvent {

    private final LobbyId lobbyId;
    private final String gameType;
    private final String winnerId;
    private final String loserId;
    private final String result;
    private final LocalDateTime eventTimestamp;

    public PlatformGameEndedEvent(Object source,
                                  LobbyId lobbyId,
                                  String gameType,
                                  String winnerId,
                                  String loserId,
                                  String result,
                                  LocalDateTime eventTimestamp) {
        super(source);
        this.lobbyId = lobbyId;
        this.gameType = gameType;
        this.winnerId = winnerId;
        this.loserId = loserId;
        this.result = result;
        this.eventTimestamp = eventTimestamp;
    }

    @Override
    public String toString() {
        return "PlatformGameEndedEvent{" +
                "lobbyId='" + lobbyId + '\'' +
                ", gameType='" + gameType + '\'' +
                ", winnerId='" + winnerId + '\'' +
                ", loserId='" + loserId + '\'' +
                ", result='" + result + '\'' +
                '}';
    }
}
