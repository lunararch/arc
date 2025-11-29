package be.kdg.ip3.arc.overlay.domain.gameinfo;

import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

import java.time.Duration;
import java.time.LocalDateTime;

@Getter
@ValueObject
public class OverlayGameInfo {
    private final String gameId;
    private final String gameName;
    private final String gameIconUrl;
    private final String lobbyId;
    private final String lobbyName;
    private final LocalDateTime sessionStartTime;
    private final int currentPlayerCount;
    private final int maxPlayerCount;

    public OverlayGameInfo(String gameId, String gameName, String gameIconUrl,
                           String lobbyId, String lobbyName, LocalDateTime sessionStartTime,
                           int currentPlayerCount, int maxPlayerCount) {
        this.gameId = gameId;
        this.gameName = gameName;
        this.gameIconUrl = gameIconUrl;
        this.lobbyId = lobbyId;
        this.lobbyName = lobbyName;
        this.sessionStartTime = sessionStartTime;
        this.currentPlayerCount = currentPlayerCount;
        this.maxPlayerCount = maxPlayerCount;
    }

    public static OverlayGameInfo empty() {
        return new OverlayGameInfo(null, null, null, null, null, null, 0, 0);
    }

    public boolean hasActiveGame() {
        return gameId != null;
    }

    public Duration getSessionDuration() {
        if (sessionStartTime == null) {
            return Duration.ZERO;
        }
        return Duration.between(sessionStartTime, LocalDateTime.now());
    }

    public String getFormattedSessionDuration() {
        Duration duration = getSessionDuration();
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        
        if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        }
        return String.format("%dm", minutes);
    }
}
