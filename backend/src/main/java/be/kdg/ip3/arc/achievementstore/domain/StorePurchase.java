package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.achievementstore.shared.StorePurchaseId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.Objects;

@Getter
@AggregateRoot
public class StorePurchase {

    private final StorePurchaseId id;
    private final ProfileId profileId;
    private final StoreItemId itemId;
    private final int pricePaid;
    private final ArcDateTime purchasedAt;

    public StorePurchase(ProfileId profileId, StoreItemId itemId, int pricePaid) {
        if (profileId == null) {
            throw new IllegalArgumentException("ProfileId cannot be null");
        }
        if (itemId == null) {
            throw new IllegalArgumentException("ItemId cannot be null");
        }
        if (pricePaid < 0) {
            throw new IllegalArgumentException("Price paid cannot be negative");
        }

        this.id = StorePurchaseId.generate();
        this.profileId = profileId;
        this.itemId = itemId;
        this.pricePaid = pricePaid;
        this.purchasedAt = ArcDateTime.now();
    }

    private StorePurchase(StorePurchaseId id, ProfileId profileId, StoreItemId itemId,
                          int pricePaid, ArcDateTime purchasedAt) {
        this.id = id;
        this.profileId = profileId;
        this.itemId = itemId;
        this.pricePaid = pricePaid;
        this.purchasedAt = purchasedAt;
    }

    public static StorePurchase reconstruct(StorePurchaseId id, ProfileId profileId,
                                            StoreItemId itemId, int pricePaid,
                                            ArcDateTime purchasedAt) {
        return new StorePurchase(id, profileId, itemId, pricePaid, purchasedAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StorePurchase that = (StorePurchase) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "StorePurchase{" +
                "id=" + id +
                ", profileId=" + profileId +
                ", itemId=" + itemId +
                ", pricePaid=" + pricePaid +
                ", purchasedAt=" + purchasedAt +
                '}';
    }
}
