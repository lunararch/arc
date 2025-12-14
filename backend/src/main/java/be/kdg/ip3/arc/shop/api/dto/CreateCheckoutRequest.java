package be.kdg.ip3.arc.shop.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCheckoutRequest(
        @NotBlank(message = "Game ID is required")
        String gameId
) {
}
