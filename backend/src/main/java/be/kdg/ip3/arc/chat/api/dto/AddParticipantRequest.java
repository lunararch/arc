package be.kdg.ip3.arc.chat.api.dto;

import jakarta.validation.constraints.NotBlank;

public record AddParticipantRequest(
        @NotBlank(message = "User ID cannot be empty")
        String userId
) {
}
