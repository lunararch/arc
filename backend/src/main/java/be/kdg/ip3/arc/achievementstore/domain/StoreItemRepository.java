package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;

import java.util.List;
import java.util.Optional;

public interface StoreItemRepository {

    StoreItem save(StoreItem item);

    Optional<StoreItem> findById(StoreItemId id);

    List<StoreItem> findAll();

    List<StoreItem> findAllActive();

    List<StoreItem> findByCategory(StoreItemCategory category);

    List<StoreItem> findActiveByCategoryOrderBySortOrder(StoreItemCategory category);

    List<StoreItem> findByIdIn(List<StoreItemId> ids);

    void delete(StoreItemId id);
}
