package be.kdg.ip3.arc.achievementstore.api.dto;

import be.kdg.ip3.arc.achievementstore.domain.StoreItem;

import java.time.LocalDateTime;

public record StoreItemDto(
        String id,
        String name,
        String description,
        String category,
        int price,
        String assetUrl,
        String previewUrl,
        String cssValue,
        boolean owned,
        boolean equipped,
        LocalDateTime createdAt
) {
    public static StoreItemDto from(StoreItem item, boolean owned, boolean equipped) {
        return new StoreItemDto(
                item.getId().id(),
                item.getName(),
                item.getDescription(),
                item.getCategory().name(),
                item.getPrice(),
                item.getAssetUrl(),
                item.getPreviewUrl(),
                item.getCssValue(),
                owned,
                equipped,
                item.getCreatedAt().dateTime()
        );
    }

    public static StoreItemDto from(StoreItem item) {
        return from(item, false, false);
    }
}
