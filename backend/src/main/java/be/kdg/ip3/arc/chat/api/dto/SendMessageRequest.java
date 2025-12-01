package be.kdg.ip3.arc.chat.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SendMessageRequest(
        @NotBlank(message = "Content cannot be empty")
        String content
) {
}
