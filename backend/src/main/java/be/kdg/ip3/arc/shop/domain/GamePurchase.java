package be.kdg.ip3.arc.shop.domain;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import be.kdg.ip3.arc.shop.shared.PurchaseId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.math.BigDecimal;

@Getter
@AggregateRoot
public class GamePurchase {

    private final PurchaseId id;
    private final ProfileId profileId;
    private final GameId gameId;
    private final BigDecimal amount;
    private final String currency;
    private final ArcDateTime createdAt;
    private PurchaseStatus status;
    private final String stripeSessionId;
    private String stripePaymentIntentId;
    private ArcDateTime completedAt;

    private GamePurchase(PurchaseId id, ProfileId profileId, GameId gameId,
                         BigDecimal amount, String currency, PurchaseStatus status,
                         String stripeSessionId, String stripePaymentIntentId,
                         ArcDateTime createdAt, ArcDateTime completedAt) {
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

    public static GamePurchase create(ProfileId profileId, GameId gameId,
                                      BigDecimal amount, String currency,
                                      String stripeSessionId) {
        if (profileId == null) {
            throw new IllegalArgumentException("Profile ID cannot be null");
        }
        if (gameId == null) {
            throw new IllegalArgumentException("Game ID cannot be null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }

        return new GamePurchase(
                PurchaseId.generate(),
                profileId,
                gameId,
                amount,
                currency.toUpperCase(),
                PurchaseStatus.PENDING,
                stripeSessionId,
                null,
                ArcDateTime.now(),
                null
        );
    }

    public static GamePurchase reconstruct(PurchaseId id, ProfileId profileId, GameId gameId,
                                           BigDecimal amount, String currency, PurchaseStatus status,
                                           String stripeSessionId, String stripePaymentIntentId,
                                           ArcDateTime createdAt, ArcDateTime completedAt) {
        return new GamePurchase(id, profileId, gameId, amount, currency, status,
                stripeSessionId, stripePaymentIntentId, createdAt, completedAt);
    }

    public void complete(String paymentIntentId) {
        if (this.status != PurchaseStatus.PENDING) {
            throw new IllegalStateException("Cannot complete a purchase that is not pending");
        }
        this.status = PurchaseStatus.COMPLETED;
        this.stripePaymentIntentId = paymentIntentId;
        this.completedAt = ArcDateTime.now();
    }

    public void fail() {
        if (this.status != PurchaseStatus.PENDING) {
            throw new IllegalStateException("Cannot fail a purchase that is not pending");
        }
        this.status = PurchaseStatus.FAILED;
    }

    public void refund() {
        if (this.status != PurchaseStatus.COMPLETED) {
            throw new IllegalStateException("Cannot refund a purchase that is not completed");
        }
        this.status = PurchaseStatus.REFUNDED;
    }

    public boolean isCompleted() {
        return this.status == PurchaseStatus.COMPLETED;
    }
}
