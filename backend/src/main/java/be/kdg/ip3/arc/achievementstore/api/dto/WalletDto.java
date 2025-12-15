package be.kdg.ip3.arc.achievementstore.api.dto;

import be.kdg.ip3.arc.achievementstore.domain.ProfileWallet;

import java.time.LocalDateTime;

public record WalletDto(
        String id,
        String profileId,
        int balance,
        int totalEarned,
        int totalSpent,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static WalletDto from(ProfileWallet wallet) {
        return new WalletDto(
                wallet.getId().id(),
                wallet.getProfileId().id(),
                wallet.getBalance(),
                wallet.getTotalEarned(),
                wallet.getTotalSpent(),
                wallet.getCreatedAt().dateTime(),
                wallet.getUpdatedAt().dateTime()
        );
    }
}
