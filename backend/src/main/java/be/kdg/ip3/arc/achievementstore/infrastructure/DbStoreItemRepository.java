package be.kdg.ip3.arc.achievementstore.infrastructure;

import be.kdg.ip3.arc.achievementstore.domain.StoreItem;
import be.kdg.ip3.arc.achievementstore.domain.StoreItemCategory;
import be.kdg.ip3.arc.achievementstore.domain.StoreItemRepository;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaStoreItemEntity;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaStoreItemRepository;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbStoreItemRepository implements StoreItemRepository {

    private final JpaStoreItemRepository jpaRepository;

    public DbStoreItemRepository(JpaStoreItemRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public StoreItem save(StoreItem item) {
        JpaStoreItemEntity entity = JpaStoreItemEntity.fromDomain(item);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<StoreItem> findById(StoreItemId id) {
        return jpaRepository.findById(id.id()).map(JpaStoreItemEntity::toDomain);
    }

    @Override
    public List<StoreItem> findAll() {
        return jpaRepository.findAll().stream()
                .map(JpaStoreItemEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreItem> findAllActive() {
        return jpaRepository.findByActiveTrue().stream()
                .map(JpaStoreItemEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreItem> findByCategory(StoreItemCategory category) {
        return jpaRepository.findByCategory(category).stream()
                .map(JpaStoreItemEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreItem> findActiveByCategoryOrderBySortOrder(StoreItemCategory category) {
        return jpaRepository.findByCategoryAndActiveTrueOrderBySortOrderAsc(category).stream()
                .map(JpaStoreItemEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<StoreItem> findByIdIn(List<StoreItemId> ids) {
        List<String> stringIds = ids.stream()
                .map(StoreItemId::id)
                .collect(Collectors.toList());
        return jpaRepository.findByIdIn(stringIds).stream()
                .map(JpaStoreItemEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(StoreItemId id) {
        jpaRepository.deleteById(id.id());
    }
}
