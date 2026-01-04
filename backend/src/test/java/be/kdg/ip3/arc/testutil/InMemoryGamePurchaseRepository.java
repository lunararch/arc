package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.domain.GamePurchaseRepository;
import be.kdg.ip3.arc.shop.domain.PurchaseStatus;
import be.kdg.ip3.arc.shop.shared.PurchaseId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryGamePurchaseRepository implements GamePurchaseRepository {

    private final Map<String, GamePurchase> purchases = new ConcurrentHashMap<>();

    @Override
    public GamePurchase save(GamePurchase purchase) {
        purchases.put(purchase.getId().id(), purchase);
        return purchase;
    }

    @Override
    public Optional<GamePurchase> findById(PurchaseId id) {
        return Optional.ofNullable(purchases.get(id.id()));
    }

    @Override
    public Optional<GamePurchase> findByStripeSessionId(String sessionId) {
        return purchases.values().stream()
                .filter(p -> sessionId.equals(p.getStripeSessionId()))
                .findFirst();
    }

    @Override
    public List<GamePurchase> findByProfileId(ProfileId profileId) {
        return purchases.values().stream()
                .filter(p -> p.getProfileId().equals(profileId))
                .collect(Collectors.toList());
    }

    @Override
    public List<GamePurchase> findByProfileIdAndStatus(ProfileId profileId, PurchaseStatus status) {
        return purchases.values().stream()
                .filter(p -> p.getProfileId().equals(profileId) && p.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<GamePurchase> findByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return purchases.values().stream()
                .filter(p -> p.getProfileId().equals(profileId) && p.getGameId().equals(gameId))
                .findFirst();
    }

    @Override
    public boolean existsByProfileIdAndGameIdAndStatus(ProfileId profileId, GameId gameId, PurchaseStatus status) {
        return purchases.values().stream()
                .anyMatch(p -> p.getProfileId().equals(profileId) 
                        && p.getGameId().equals(gameId) 
                        && p.getStatus() == status);
    }

    @Override
    public List<GameId> findOwnedGameIdsByProfileId(ProfileId profileId) {
        return purchases.values().stream()
                .filter(p -> p.getProfileId().equals(profileId) && p.getStatus() == PurchaseStatus.COMPLETED)
                .map(GamePurchase::getGameId)
                .distinct()
                .collect(Collectors.toList());
    }

    public void clear() {
        purchases.clear();
    }

    public int count() {
        return purchases.size();
    }

    public List<GamePurchase> findAll() {
        return new ArrayList<>(purchases.values());
    }
}
