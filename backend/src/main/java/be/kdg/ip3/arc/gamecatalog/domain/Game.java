package be.kdg.ip3.arc.gamecatalog.domain;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class Game {
    private final GameId gameId;
    private final String name;
    private String description;
    private String version;
    private String iconUrl;
    private String gameUrl;
    private GameStatus status;
    private final LocalDateTime registeredAt;
    private LocalDateTime lastHeartbeat;
    private List<String> achievements;

    public static final int HEARTBEAT_TIMEOUT_MINUTES = 5;

    public Game(GameId gameId, String name, String description, String version,
                 String iconUrl, String gameUrl, GameStatus status,
                 LocalDateTime registeredAt, LocalDateTime lastHeartbeat,
                 List<String> achievements) {
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.status = status;
        this.registeredAt = registeredAt;
        this.lastHeartbeat = lastHeartbeat;
        this.achievements = achievements;
    }

    public static Game create(String name, String description, String version,
                              String iconUrl, String gameUrl) {
        return new Game(
                GameId.generate(),
                name,
                description,
                version,
                iconUrl,
                gameUrl,
                GameStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now(),
                null
        );
    }

    public static Game reconstruct(GameId gameId, String name, String description, String version,
                                   String iconUrl, String gameUrl, GameStatus status,
                                   LocalDateTime registeredAt, LocalDateTime lastHeartbeat,
                                   List<String> achievements) {
        return new Game(gameId, name, description, version, iconUrl, gameUrl,
                status, registeredAt, lastHeartbeat, achievements);
    }

    public void updateHeartbeat() {
        this.lastHeartbeat = LocalDateTime.now();
        this.status = GameStatus.ACTIVE;
    }

    public void deactivate() {
        this.status = GameStatus.INACTIVE;
    }

    public boolean isOnline() {
        return status == GameStatus.ACTIVE &&
                lastHeartbeat.plusMinutes(HEARTBEAT_TIMEOUT_MINUTES).isAfter(LocalDateTime.now());
    }

    public Game updateDetails(String description, String version, String iconUrl,
                              String gameUrl, List<String> achievements) {
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.achievements = achievements;
        this.lastHeartbeat = LocalDateTime.now();
        return this;
    }
}
