package be.kdg.ip3.arc.favorites.api.dto;

import java.util.Set;

public record FavoriteGameIdsResponse(
        Set<String> favoriteGameIds
) {
}
