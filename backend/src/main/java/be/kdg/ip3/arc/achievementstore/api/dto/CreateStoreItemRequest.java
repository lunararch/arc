package be.kdg.ip3.arc.achievementstore.api.dto;

import be.kdg.ip3.arc.achievementstore.domain.StoreItemCategory;

public record CreateStoreItemRequest(
        String name,
        String description,
        StoreItemCategory category,
        int price,
        String assetUrl,
        String previewUrl,
        String cssValue,
        int sortOrder
) {
}
