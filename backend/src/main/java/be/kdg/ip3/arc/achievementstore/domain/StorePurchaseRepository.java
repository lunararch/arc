package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.achievementstore.shared.StorePurchaseId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.List;
import java.util.Optional;

public interface StorePurchaseRepository {

    StorePurchase save(StorePurchase purchase);

    Optional<StorePurchase> findById(StorePurchaseId id);

    List<StorePurchase> findByProfileId(ProfileId profileId);

    boolean existsByProfileIdAndItemId(ProfileId profileId, StoreItemId itemId);

    List<StoreItemId> findOwnedItemIdsByProfileId(ProfileId profileId);
}
