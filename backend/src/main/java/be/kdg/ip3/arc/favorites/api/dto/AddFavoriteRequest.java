package be.kdg.ip3.arc.favorites.api.dto;

import jakarta.validation.constraints.NotBlank;

public record AddFavoriteRequest(
        @NotBlank(message = "Game ID is required")
        String gameId
) {
}
