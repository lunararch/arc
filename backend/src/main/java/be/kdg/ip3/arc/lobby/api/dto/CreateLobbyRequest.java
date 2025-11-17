package be.kdg.ip3.arc.lobby.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLobbyRequest(
        @NotBlank(message = "Game ID is required")
        String gameId,
        
        @NotBlank(message = "Lobby name is required")
        String name,
        
        @NotNull(message = "Minimum players is required")
        @Min(value = 1, message = "Minimum players must be at least 1")
        Integer minPlayers,
        
        @NotNull(message = "Maximum players is required")
        @Min(value = 1, message = "Maximum players must be at least 1")
        Integer maxPlayers
) {
}
