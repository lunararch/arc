package be.kdg.ip3.arc.gamecatalog.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class GameDTO {
    private String gameId;
    private String name;
    private String description;
    private String version;
    private String iconUrl;
    private String gameUrl;
    private String status;
    private LocalDateTime registeredAt;
    private LocalDateTime lastHeartbeat;
    @JsonProperty("isOnline")
    private boolean isOnline;
    private List<String> achievements;

    public GameDTO(String gameId, String name, String description, String version,
                   String iconUrl, String gameUrl, String status,
                   LocalDateTime registeredAt, LocalDateTime lastHeartbeat,
                   boolean isOnline, List<String> achievements) {
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.status = status;
        this.registeredAt = registeredAt;
        this.lastHeartbeat = lastHeartbeat;
        this.isOnline = isOnline;
        this.achievements = achievements;
    }
}
