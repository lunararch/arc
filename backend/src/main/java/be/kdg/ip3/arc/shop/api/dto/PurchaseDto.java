package be.kdg.ip3.arc.shop.api.dto;

import be.kdg.ip3.arc.shop.domain.PurchaseStatus;

import java.math.BigDecimal;

public record PurchaseDto(
        String purchaseId,
        String gameId,
        String gameName,
        BigDecimal amount,
        String currency,
        PurchaseStatus status,
        String createdAt,
        String completedAt
) {
}
