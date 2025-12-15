package be.kdg.ip3.arc.achievementstore.infrastructure;

import be.kdg.ip3.arc.achievementstore.domain.StorePurchase;
import be.kdg.ip3.arc.achievementstore.domain.StorePurchaseRepository;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaStorePurchaseEntity;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaStorePurchaseRepository;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.achievementstore.shared.StorePurchaseId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbStorePurchaseRepository implements StorePurchaseRepository {

    private final JpaStorePurchaseRepository jpaRepository;

    public DbStorePurchaseRepository(JpaStorePurchaseRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public StorePurchase save(StorePurchase purchase) {
        JpaStorePurchaseEntity entity = JpaStorePurchaseEntity.fromDomain(purchase);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<StorePurchase> findById(StorePurchaseId id) {
        return jpaRepository.findById(id.id()).map(JpaStorePurchaseEntity::toDomain);
    }

    @Override
    public List<StorePurchase> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileId(profileId.id()).stream()
                .map(JpaStorePurchaseEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByProfileIdAndItemId(ProfileId profileId, StoreItemId itemId) {
        return jpaRepository.existsByProfileIdAndItemId(profileId.id(), itemId.id());
    }

    @Override
    public List<StoreItemId> findOwnedItemIdsByProfileId(ProfileId profileId) {
        return jpaRepository.findItemIdsByProfileId(profileId.id()).stream()
                .map(StoreItemId::of)
                .collect(Collectors.toList());
    }
}
