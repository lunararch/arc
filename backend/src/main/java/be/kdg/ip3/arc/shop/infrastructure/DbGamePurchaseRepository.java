package be.kdg.ip3.arc.shop.infrastructure;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.domain.GamePurchaseRepository;
import be.kdg.ip3.arc.shop.domain.PurchaseStatus;
import be.kdg.ip3.arc.shop.infrastructure.jpa.JpaGamePurchaseEntity;
import be.kdg.ip3.arc.shop.infrastructure.jpa.JpaGamePurchaseRepository;
import be.kdg.ip3.arc.shop.shared.PurchaseId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbGamePurchaseRepository implements GamePurchaseRepository {

    private final JpaGamePurchaseRepository jpaRepository;

    public DbGamePurchaseRepository(JpaGamePurchaseRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public GamePurchase save(GamePurchase purchase) {
        JpaGamePurchaseEntity entity = JpaGamePurchaseEntity.fromDomain(purchase);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<GamePurchase> findById(PurchaseId id) {
        return jpaRepository.findById(id.id()).map(JpaGamePurchaseEntity::toDomain);
    }

    @Override
    public Optional<GamePurchase> findByStripeSessionId(String stripeSessionId) {
        return jpaRepository.findByStripeSessionId(stripeSessionId).map(JpaGamePurchaseEntity::toDomain);
    }

    @Override
    public List<GamePurchase> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileId(profileId.id())
                .stream()
                .map(JpaGamePurchaseEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<GamePurchase> findByProfileIdAndStatus(ProfileId profileId, PurchaseStatus status) {
        return jpaRepository.findByProfileIdAndStatus(profileId.id(), status)
                .stream()
                .map(JpaGamePurchaseEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<GamePurchase> findByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaRepository.findByProfileIdAndGameId(profileId.id(), gameId.id())
                .map(JpaGamePurchaseEntity::toDomain);
    }

    @Override
    public boolean existsByProfileIdAndGameIdAndStatus(ProfileId profileId, GameId gameId, PurchaseStatus status) {
        return jpaRepository.existsByProfileIdAndGameIdAndStatus(profileId.id(), gameId.id(), status);
    }

    @Override
    public List<GameId> findOwnedGameIdsByProfileId(ProfileId profileId) {
        return jpaRepository.findOwnedGameIdsByProfileId(profileId.id())
                .stream()
                .map(GameId::of)
                .collect(Collectors.toList());
    }
}
