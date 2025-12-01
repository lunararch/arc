package be.kdg.ip3.arc.chat.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CreateGroupChatRequest(
        @NotBlank(message = "Name cannot be empty")
        String name,
        
        @NotEmpty(message = "Participant IDs cannot be empty")
        Set<String> participantIds
) {
}
