package be.kdg.ip3.arc.achievementstore.api.dto;

import be.kdg.ip3.arc.achievementstore.domain.StorePurchase;

import java.time.LocalDateTime;

public record StorePurchaseDto(
        String id,
        String profileId,
        String itemId,
        String itemName,
        String itemCategory,
        int pricePaid,
        LocalDateTime purchasedAt
) {
    public static StorePurchaseDto from(StorePurchase purchase, String itemName, String itemCategory) {
        return new StorePurchaseDto(
                purchase.getId().id(),
                purchase.getProfileId().id(),
                purchase.getItemId().id(),
                itemName,
                itemCategory,
                purchase.getPricePaid(),
                purchase.getPurchasedAt().dateTime()
        );
    }
}
