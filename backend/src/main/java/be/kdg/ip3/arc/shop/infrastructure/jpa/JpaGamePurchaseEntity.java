package be.kdg.ip3.arc.shop.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.domain.PurchaseStatus;
import be.kdg.ip3.arc.shop.shared.PurchaseId;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_purchases", indexes = {
        @Index(name = "idx_purchase_profile_id", columnList = "profile_id"),
        @Index(name = "idx_purchase_game_id", columnList = "game_id"),
        @Index(name = "idx_purchase_stripe_session", columnList = "stripe_session_id"),
        @Index(name = "idx_purchase_status", columnList = "status")
})
@Getter
public class JpaGamePurchaseEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "profile_id", nullable = false, length = 50)
    private String profileId;

    @Column(name = "game_id", nullable = false, length = 50)
    private String gameId;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PurchaseStatus status;

    @Column(name = "stripe_session_id", length = 255)
    private String stripeSessionId;

    @Column(name = "stripe_payment_intent_id", length = 255)
    private String stripePaymentIntentId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected JpaGamePurchaseEntity() {
    } //for JPA

    public JpaGamePurchaseEntity(String id, String profileId, String gameId,
                                 BigDecimal amount, String currency, PurchaseStatus status,
                                 String stripeSessionId, String stripePaymentIntentId,
                                 LocalDateTime createdAt, LocalDateTime completedAt) {
        this.id = id;
        this.profileId = profileId;
        this.gameId = gameId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.stripeSessionId = stripeSessionId;
        this.stripePaymentIntentId = stripePaymentIntentId;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public static JpaGamePurchaseEntity fromDomain(GamePurchase purchase) {
        return new JpaGamePurchaseEntity(
                purchase.getId().id(),
                purchase.getProfileId().id(),
                purchase.getGameId().id(),
                purchase.getAmount(),
                purchase.getCurrency(),
                purchase.getStatus(),
                purchase.getStripeSessionId(),
                purchase.getStripePaymentIntentId(),
                purchase.getCreatedAt().dateTime(),
                purchase.getCompletedAt() != null ? purchase.getCompletedAt().dateTime() : null
        );
    }

    public GamePurchase toDomain() {
        return GamePurchase.reconstruct(
                PurchaseId.of(this.id),
                ProfileId.of(this.profileId),
                GameId.of(this.gameId),
                this.amount,
                this.currency,
                this.status,
                this.stripeSessionId,
                this.stripePaymentIntentId,
                ArcDateTime.of(this.createdAt),
                this.completedAt != null ? ArcDateTime.of(this.completedAt) : null
        );
    }
}
