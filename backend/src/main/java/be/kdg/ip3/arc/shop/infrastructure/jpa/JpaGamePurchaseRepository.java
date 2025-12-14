package be.kdg.ip3.arc.shop.infrastructure.jpa;

import be.kdg.ip3.arc.shop.domain.PurchaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaGamePurchaseRepository extends JpaRepository<JpaGamePurchaseEntity, String> {

    Optional<JpaGamePurchaseEntity> findByStripeSessionId(String stripeSessionId);

    List<JpaGamePurchaseEntity> findByProfileId(String profileId);

    List<JpaGamePurchaseEntity> findByProfileIdAndStatus(String profileId, PurchaseStatus status);

    Optional<JpaGamePurchaseEntity> findByProfileIdAndGameId(String profileId, String gameId);

    boolean existsByProfileIdAndGameIdAndStatus(String profileId, String gameId, PurchaseStatus status);

    @Query("SELECT p.gameId FROM JpaGamePurchaseEntity p WHERE p.profileId = :profileId AND p.status = 'COMPLETED'")
    List<String> findOwnedGameIdsByProfileId(@Param("profileId") String profileId);
}
