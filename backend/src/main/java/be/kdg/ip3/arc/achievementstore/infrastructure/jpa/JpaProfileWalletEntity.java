package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import be.kdg.ip3.arc.achievementstore.domain.ProfileWallet;
import be.kdg.ip3.arc.achievementstore.shared.WalletId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "profile_wallets", indexes = {
        @Index(name = "idx_wallet_profile_id", columnList = "profile_id", unique = true)
})
@Getter
public class JpaProfileWalletEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "profile_id", nullable = false, unique = true, length = 50)
    private String profileId;

    @Column(name = "balance", nullable = false)
    private int balance;

    @Column(name = "total_earned", nullable = false)
    private int totalEarned;

    @Column(name = "total_spent", nullable = false)
    private int totalSpent;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected JpaProfileWalletEntity() {
    }

    public JpaProfileWalletEntity(String id, String profileId, int balance, int totalEarned,
                                  int totalSpent, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.profileId = profileId;
        this.balance = balance;
        this.totalEarned = totalEarned;
        this.totalSpent = totalSpent;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static JpaProfileWalletEntity fromDomain(ProfileWallet wallet) {
        return new JpaProfileWalletEntity(
                wallet.getId().id(),
                wallet.getProfileId().id(),
                wallet.getBalance(),
                wallet.getTotalEarned(),
                wallet.getTotalSpent(),
                wallet.getCreatedAt().dateTime(),
                wallet.getUpdatedAt().dateTime()
        );
    }

    public ProfileWallet toDomain() {
        return ProfileWallet.reconstruct(
                WalletId.of(this.id),
                ProfileId.of(this.profileId),
                this.balance,
                this.totalEarned,
                this.totalSpent,
                ArcDateTime.of(this.createdAt),
                ArcDateTime.of(this.updatedAt)
        );
    }
}
