package be.kdg.ip3.arc.favorites.api.dto;

public record FavoriteGameDto(
        String gameId,
        String name,
        String description,
        String iconUrl,
        String gameUrl,
        boolean isOnline,
        String addedAt
) {
}
