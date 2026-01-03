package be.kdg.ip3.arc.shop.api.dto;

import java.math.BigDecimal;

public record ShopGameDto(
        String gameId,
        String name,
        String description,
        String iconUrl,
        BigDecimal price,
        String currency,
        boolean isOnline,
        boolean isOwned,
        int currentPlayersCount
) {
}
