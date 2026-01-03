package be.kdg.ip3.arc.shop.api.dto;

public record LibraryGameDto(
        String gameId,
        String name,
        String description,
        String iconUrl,
        String gameUrl,
        boolean isOnline,
        String purchasedAt,
        int currentPlayersCount
) {
}
