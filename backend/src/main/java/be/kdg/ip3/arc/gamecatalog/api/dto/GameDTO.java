package be.kdg.ip3.arc.gamecatalog.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record GameDTO(
    String gameId,
    String name,
    String description,
    String version,
    String iconUrl,
    String gameUrl,
    String status,
    LocalDateTime registeredAt,
    LocalDateTime lastHeartbeat,
    @JsonProperty("isOnline") boolean isOnline,
    List<AchievementDefinitionDto> achievements,
    int currentPlayersCount,
    BigDecimal price,
    String currency,
    String rules
) {
}
