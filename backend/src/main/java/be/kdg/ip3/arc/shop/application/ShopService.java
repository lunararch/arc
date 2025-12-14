package be.kdg.ip3.arc.shop.application;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.api.dto.PurchaseDto;
import be.kdg.ip3.arc.shop.config.StripeConfig;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.domain.GamePurchaseRepository;
import be.kdg.ip3.arc.shop.domain.PurchaseStatus;
import be.kdg.ip3.arc.shop.exceptions.GameAlreadyOwnedException;
import be.kdg.ip3.arc.shop.exceptions.PaymentProcessingException;
import be.kdg.ip3.arc.shop.exceptions.PurchaseNotFoundException;
import be.kdg.ip3.arc.shop.exceptions.StripeConfigurationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionCreateParams.LineItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class ShopService {

    private static final Logger log = LoggerFactory.getLogger(ShopService.class);

    private final GamePurchaseRepository purchaseRepository;
    private final GameRepository gameRepository;
    private final StripeConfig stripeConfig;

    public ShopService(GamePurchaseRepository purchaseRepository,
                       GameRepository gameRepository,
                       StripeConfig stripeConfig) {
        this.purchaseRepository = purchaseRepository;
        this.gameRepository = gameRepository;
        this.stripeConfig = stripeConfig;
    }

    public List<Game> getShopGames() {
        return gameRepository.findAllActive();
    }

    public List<Game> getOwnedGames(ProfileId profileId) {
        log.info("Getting owned games for profile: {}", profileId.id());
        List<GameId> ownedGameIds = purchaseRepository.findOwnedGameIdsByProfileId(profileId);
        log.info("Found {} owned game IDs: {}", ownedGameIds.size(), ownedGameIds);

        List<Game> games = new ArrayList<>();
        for (GameId gameId : ownedGameIds) {
            Optional<Game> game = gameRepository.findById(gameId);
            if (game.isPresent()) {
                games.add(game.get());
            } else {
                log.warn("Game not found for ID: {}", gameId.id());
            }
        }

        log.info("Returning {} owned games", games.size());
        return games;
    }

    public boolean ownsGame(ProfileId profileId, GameId gameId) {
        return purchaseRepository.existsByProfileIdAndGameIdAndStatus(
                profileId, gameId, PurchaseStatus.COMPLETED);
    }

    public String createCheckoutSession(ProfileId profileId, GameId gameId) {
        if (!stripeConfig.isConfigured()) {
            throw new StripeConfigurationException("Stripe is not configured");
        }

        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId.id()));

        if (ownsGame(profileId, gameId)) {
            throw new GameAlreadyOwnedException(gameId, profileId);
        }

        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(stripeConfig.getSuccessUrl() + "&session_id={CHECKOUT_SESSION_ID}")
                    .setCancelUrl(stripeConfig.getCancelUrl())
                    .addLineItem(
                            LineItem.builder()
                                    .setQuantity(1L)
                                    .setPriceData(
                                            LineItem.PriceData.builder()
                                                    .setCurrency(game.getCurrency().toLowerCase())
                                                    .setUnitAmount(game.getPriceInCents())
                                                    .setProductData(
                                                            LineItem.PriceData.ProductData.builder()
                                                                    .setName(game.getName())
                                                                    .setDescription(game.getDescription() != null && !game.getDescription().isEmpty()
                                                                            ? game.getDescription()
                                                                            : "Purchase " + game.getName())
                                                                    .build()
                                                    )
                                                    .build()
                                    )
                                    .build()
                    )
                    .putMetadata("gameId", gameId.id())
                    .putMetadata("profileId", profileId.id())
                    .build();

            Session session = Session.create(params);

            GamePurchase purchase = GamePurchase.create(
                    profileId,
                    gameId,
                    game.getPrice(),
                    game.getCurrency(),
                    session.getId()
            );
            purchaseRepository.save(purchase);

            log.info("Created checkout session {} for game {} by profile {}",
                    session.getId(), gameId.id(), profileId.id());

            return session.getUrl();

        } catch (StripeException e) {
            log.error("Failed to create Stripe checkout session", e);
            throw new PaymentProcessingException("Failed to create checkout session: " + e.getMessage(), e);
        }
    }


    public void handleWebhookEvent(String payload, String sigHeader) {
        if (!stripeConfig.isConfigured()) {
            log.warn("Stripe webhook received but Stripe is not configured");
            return;
        }

        Event event;
        try {
            event = Webhook.constructEvent(
                    payload, sigHeader, stripeConfig.getWebhookSecret()
            );
        } catch (SignatureVerificationException e) {
            log.error("Invalid Stripe webhook signature", e);
            throw new PaymentProcessingException("Invalid webhook signature");
        }

        log.info("Received Stripe webhook event: {}", event.getType());

        switch (event.getType()) {
            case "checkout.session.completed" -> handleCheckoutSessionCompleted(event);
            case "checkout.session.expired" -> handleCheckoutSessionExpired(event);
            default -> log.debug("Unhandled event type: {}", event.getType());
        }
    }

    private void handleCheckoutSessionCompleted(Event event) {
        Session session = (Session) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new PaymentProcessingException("Failed to deserialize checkout session"));

        String sessionId = session.getId();
        String paymentIntentId = session.getPaymentIntent();

        GamePurchase purchase = purchaseRepository.findByStripeSessionId(sessionId)
                .orElseThrow(() -> new PurchaseNotFoundException("sessionId", sessionId));

        purchase.complete(paymentIntentId);
        purchaseRepository.save(purchase);

        log.info("Purchase completed: {} for game {} by profile {}",
                purchase.getId().id(), purchase.getGameId().id(), purchase.getProfileId().id());
    }

    private void handleCheckoutSessionExpired(Event event) {
        Session session = (Session) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new PaymentProcessingException("Failed to deserialize checkout session"));

        String sessionId = session.getId();

        purchaseRepository.findByStripeSessionId(sessionId).ifPresent(purchase -> {
            purchase.fail();
            purchaseRepository.save(purchase);
            log.info("Purchase failed/expired: {}", purchase.getId().id());
        });
    }

    public List<GamePurchase> getPurchaseHistory(ProfileId profileId) {
        return purchaseRepository.findByProfileId(profileId);
    }

    public boolean verifyCheckoutSession(String sessionId) {
        if (!stripeConfig.isConfigured()) {
            return false;
        }

        try {
            Session session = Session.retrieve(sessionId);

            if ("complete".equals(session.getStatus())) {
                purchaseRepository.findByStripeSessionId(sessionId).ifPresent(purchase -> {
                    if (purchase.getStatus() == PurchaseStatus.PENDING) {
                        purchase.complete(session.getPaymentIntent());
                        purchaseRepository.save(purchase);
                        log.info("Purchase verified and completed via session check: {}", purchase.getId().id());
                    }
                });
                return true;
            }
            return false;
        } catch (StripeException e) {
            log.error("Failed to verify checkout session", e);
            return false;
        }
    }

    public List<GameId> getOwnedGameIds(ProfileId profileId) {
        return purchaseRepository.findOwnedGameIdsByProfileId(profileId);
    }

    public List<GamePurchase> getCompletedPurchases(ProfileId profileId) {
        return purchaseRepository.findByProfileIdAndStatus(profileId, PurchaseStatus.COMPLETED);
    }

    public List<PurchaseDto> getPurchaseHistoryWithGameNames(ProfileId profileId) {
        List<GamePurchase> purchases = purchaseRepository.findByProfileId(profileId);

        Set<GameId> gameIds = new HashSet<>();
        for (GamePurchase purchase : purchases) {
            gameIds.add(purchase.getGameId());
        }

        Map<String, String> gameNames = new HashMap<>();
        for (GameId gameId : gameIds) {
            Optional<Game> game = gameRepository.findById(gameId);
            game.ifPresent(value -> gameNames.put(gameId.id(), value.getName()));
        }

        List<PurchaseDto> purchaseDtos = new ArrayList<>();
        for (GamePurchase purchase : purchases) {
            String gameName = gameNames.getOrDefault(purchase.getGameId().id(), "Unknown Game");

            purchaseDtos.add(new PurchaseDto(
                    purchase.getId().id(),
                    purchase.getGameId().id(),
                    gameName,
                    purchase.getAmount(),
                    purchase.getCurrency(),
                    purchase.getStatus(),
                    purchase.getCreatedAt().toString(),
                    purchase.getCompletedAt() != null ? purchase.getCompletedAt().toString() : null
            ));
        }

        return purchaseDtos;
    }
}
