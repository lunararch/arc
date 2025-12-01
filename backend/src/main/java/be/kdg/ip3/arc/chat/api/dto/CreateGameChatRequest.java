package be.kdg.ip3.arc.chat.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CreateGameChatRequest(
        @NotBlank(message = "Game session ID cannot be empty")
        String gameSessionId,
        
        @NotBlank(message = "Game name cannot be empty")
        String gameName,
        
        @NotEmpty(message = "Player IDs cannot be empty")
        Set<String> playerIds
) {
}
