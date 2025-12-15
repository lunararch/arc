package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import be.kdg.ip3.arc.achievementstore.domain.StorePurchase;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.achievementstore.shared.StorePurchaseId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "store_purchases", indexes = {
        @Index(name = "idx_store_purchase_profile_id", columnList = "profile_id"),
        @Index(name = "idx_store_purchase_item_id", columnList = "item_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_profile_item", columnNames = {"profile_id", "item_id"})
})
@Getter
public class JpaStorePurchaseEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "profile_id", nullable = false, length = 50)
    private String profileId;

    @Column(name = "item_id", nullable = false, length = 50)
    private String itemId;

    @Column(name = "price_paid", nullable = false)
    private int pricePaid;

    @Column(name = "purchased_at", nullable = false)
    private LocalDateTime purchasedAt;

    protected JpaStorePurchaseEntity() {
    }

    public JpaStorePurchaseEntity(String id, String profileId, String itemId,
                                  int pricePaid, LocalDateTime purchasedAt) {
        this.id = id;
        this.profileId = profileId;
        this.itemId = itemId;
        this.pricePaid = pricePaid;
        this.purchasedAt = purchasedAt;
    }

    public static JpaStorePurchaseEntity fromDomain(StorePurchase purchase) {
        return new JpaStorePurchaseEntity(
                purchase.getId().id(),
                purchase.getProfileId().id(),
                purchase.getItemId().id(),
                purchase.getPricePaid(),
                purchase.getPurchasedAt().dateTime()
        );
    }

    public StorePurchase toDomain() {
        return StorePurchase.reconstruct(
                StorePurchaseId.of(this.id),
                ProfileId.of(this.profileId),
                StoreItemId.of(this.itemId),
                this.pricePaid,
                ArcDateTime.of(this.purchasedAt)
        );
    }
}
