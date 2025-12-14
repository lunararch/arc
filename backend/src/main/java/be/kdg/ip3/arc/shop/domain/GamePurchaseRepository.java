package be.kdg.ip3.arc.shop.domain;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.shared.PurchaseId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GamePurchaseRepository {

    GamePurchase save(GamePurchase purchase);

    Optional<GamePurchase> findById(PurchaseId id);

    Optional<GamePurchase> findByStripeSessionId(String stripeSessionId);

    List<GamePurchase> findByProfileId(ProfileId profileId);

    List<GamePurchase> findByProfileIdAndStatus(ProfileId profileId, PurchaseStatus status);

    Optional<GamePurchase> findByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    boolean existsByProfileIdAndGameIdAndStatus(ProfileId profileId, GameId gameId, PurchaseStatus status);

    List<GameId> findOwnedGameIdsByProfileId(ProfileId profileId);
}
