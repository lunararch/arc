package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.WalletId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.Objects;

@Getter
@AggregateRoot
public class ProfileWallet {

    private final WalletId id;
    private final ProfileId profileId;
    private final ArcDateTime createdAt;
    private int balance;
    private int totalEarned;
    private int totalSpent;
    private ArcDateTime updatedAt;

    public ProfileWallet(ProfileId profileId) {
        if (profileId == null) {
            throw new IllegalArgumentException("ProfileId cannot be null");
        }

        this.id = WalletId.generate();
        this.profileId = profileId;
        this.balance = 0;
        this.totalEarned = 0;
        this.totalSpent = 0;
        this.createdAt = ArcDateTime.now();
        this.updatedAt = ArcDateTime.now();
    }

    private ProfileWallet(WalletId id, ProfileId profileId, int balance, int totalEarned,
                          int totalSpent, ArcDateTime createdAt, ArcDateTime updatedAt) {
        this.id = id;
        this.profileId = profileId;
        this.balance = balance;
        this.totalEarned = totalEarned;
        this.totalSpent = totalSpent;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ProfileWallet reconstruct(WalletId id, ProfileId profileId, int balance,
                                            int totalEarned, int totalSpent,
                                            ArcDateTime createdAt, ArcDateTime updatedAt) {
        return new ProfileWallet(id, profileId, balance, totalEarned, totalSpent, createdAt, updatedAt);
    }

    public void addCredits(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        this.balance += amount;
        this.totalEarned += amount;
        this.updatedAt = ArcDateTime.now();
    }

    public void spendCredits(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Spend amount must be positive");
        }
        if (amount > this.balance) {
            throw new IllegalStateException("Insufficient credits. Balance: " + balance + ", Required: " + amount);
        }
        this.balance -= amount;
        this.totalSpent += amount;
        this.updatedAt = ArcDateTime.now();
    }

    public boolean canAfford(int amount) {
        return this.balance >= amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProfileWallet wallet = (ProfileWallet) o;
        return Objects.equals(id, wallet.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ProfileWallet{" +
                "id=" + id +
                ", profileId=" + profileId +
                ", balance=" + balance +
                ", totalEarned=" + totalEarned +
                ", totalSpent=" + totalSpent +
                '}';
    }
}
