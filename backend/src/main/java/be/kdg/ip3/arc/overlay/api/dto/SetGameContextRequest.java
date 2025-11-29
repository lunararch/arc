package be.kdg.ip3.arc.overlay.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SetGameContextRequest(
        @NotBlank(message = "Game ID is required")
        String gameId,
        
        String lobbyId
) {}
