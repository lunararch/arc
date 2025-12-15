package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import be.kdg.ip3.arc.achievementstore.domain.StoreItemCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaStoreItemRepository extends JpaRepository<JpaStoreItemEntity, String> {

    List<JpaStoreItemEntity> findByActiveTrue();

    List<JpaStoreItemEntity> findByCategory(StoreItemCategory category);

    List<JpaStoreItemEntity> findByCategoryAndActiveTrueOrderBySortOrderAsc(StoreItemCategory category);

    List<JpaStoreItemEntity> findByIdIn(List<String> ids);
}
