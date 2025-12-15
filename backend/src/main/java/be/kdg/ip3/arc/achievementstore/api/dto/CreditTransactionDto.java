package be.kdg.ip3.arc.achievementstore.api.dto;

import be.kdg.ip3.arc.achievementstore.domain.CreditTransaction;

import java.time.LocalDateTime;

public record CreditTransactionDto(
        String id,
        String profileId,
        String type,
        int amount,
        int balanceAfter,
        String description,
        String referenceId,
        LocalDateTime createdAt
) {
    public static CreditTransactionDto from(CreditTransaction transaction) {
        return new CreditTransactionDto(
                transaction.getId().id(),
                transaction.getProfileId().id(),
                transaction.getType().name(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getReferenceId(),
                transaction.getCreatedAt().dateTime()
        );
    }
}
