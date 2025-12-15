package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.CreditTransactionId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.Objects;


@Getter
@AggregateRoot
public class CreditTransaction {

    private final CreditTransactionId id;
    private final ProfileId profileId;
    private final CreditTransactionType type;
    private final int amount;
    private final int balanceAfter;
    private final String description;
    private final String referenceId;
    private final ArcDateTime createdAt;

    public CreditTransaction(ProfileId profileId, CreditTransactionType type, int amount,
                             int balanceAfter, String description, String referenceId) {
        if (profileId == null) {
            throw new IllegalArgumentException("ProfileId cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null");
        }
        if (amount == 0) {
            throw new IllegalArgumentException("Transaction amount cannot be zero");
        }

        this.id = CreditTransactionId.generate();
        this.profileId = profileId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description != null ? description.trim() : "";
        this.referenceId = referenceId;
        this.createdAt = ArcDateTime.now();
    }

    private CreditTransaction(CreditTransactionId id, ProfileId profileId, CreditTransactionType type,
                              int amount, int balanceAfter, String description, String referenceId,
                              ArcDateTime createdAt) {
        this.id = id;
        this.profileId = profileId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.referenceId = referenceId;
        this.createdAt = createdAt;
    }

    public static CreditTransaction reconstruct(CreditTransactionId id, ProfileId profileId,
                                                CreditTransactionType type, int amount,
                                                int balanceAfter, String description,
                                                String referenceId, ArcDateTime createdAt) {
        return new CreditTransaction(id, profileId, type, amount, balanceAfter, description,
                referenceId, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreditTransaction that = (CreditTransaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CreditTransaction{" +
                "id=" + id +
                ", profileId=" + profileId +
                ", type=" + type +
                ", amount=" + amount +
                ", balanceAfter=" + balanceAfter +
                '}';
    }
}
