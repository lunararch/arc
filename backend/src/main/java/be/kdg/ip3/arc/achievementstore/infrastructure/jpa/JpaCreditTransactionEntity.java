package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import be.kdg.ip3.arc.achievementstore.domain.CreditTransaction;
import be.kdg.ip3.arc.achievementstore.domain.CreditTransactionType;
import be.kdg.ip3.arc.achievementstore.shared.CreditTransactionId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "credit_transactions", indexes = {
        @Index(name = "idx_credit_tx_profile_id", columnList = "profile_id"),
        @Index(name = "idx_credit_tx_type", columnList = "type"),
        @Index(name = "idx_credit_tx_created_at", columnList = "created_at")
})
@Getter
public class JpaCreditTransactionEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "profile_id", nullable = false, length = 50)
    private String profileId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private CreditTransactionType type;

    @Column(name = "amount", nullable = false)
    private int amount;

    @Column(name = "balance_after", nullable = false)
    private int balanceAfter;

    @Column(name = "description")
    private String description;

    @Column(name = "reference_id", length = 50)
    private String referenceId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected JpaCreditTransactionEntity() {
    } //for JPA

    public JpaCreditTransactionEntity(String id, String profileId, CreditTransactionType type,
                                      int amount, int balanceAfter, String description,
                                      String referenceId, LocalDateTime createdAt) {
        this.id = id;
        this.profileId = profileId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.referenceId = referenceId;
        this.createdAt = createdAt;
    }

    public static JpaCreditTransactionEntity fromDomain(CreditTransaction transaction) {
        return new JpaCreditTransactionEntity(
                transaction.getId().id(),
                transaction.getProfileId().id(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getDescription(),
                transaction.getReferenceId(),
                transaction.getCreatedAt().dateTime()
        );
    }

    public CreditTransaction toDomain() {
        return CreditTransaction.reconstruct(
                CreditTransactionId.of(this.id),
                ProfileId.of(this.profileId),
                this.type,
                this.amount,
                this.balanceAfter,
                this.description,
                this.referenceId,
                ArcDateTime.of(this.createdAt)
        );
    }
}
