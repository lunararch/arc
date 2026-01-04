package be.kdg.ip3.arc.shop;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.application.ShopService;
import be.kdg.ip3.arc.shop.config.StripeConfig;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.exceptions.GameAlreadyOwnedException;
import be.kdg.ip3.arc.shop.exceptions.StripeConfigurationException;
import be.kdg.ip3.arc.testutil.InMemoryGamePurchaseRepository;
import be.kdg.ip3.arc.testutil.InMemoryGameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Shop Service")
class ShopServiceSociableTest {

    private ShopService shopService;
    private InMemoryGamePurchaseRepository purchaseRepository;
    private InMemoryGameRepository gameRepository;
    private StripeConfig stripeConfig;

    private ProfileId profileId;
    private Game testGame;

    @BeforeEach
    void setUp() {
        purchaseRepository = new InMemoryGamePurchaseRepository();
        gameRepository = new InMemoryGameRepository();
        stripeConfig = mock(StripeConfig.class);
        
        shopService = new ShopService(purchaseRepository, gameRepository, stripeConfig);

        profileId = aProfileId();
        testGame = aGame()
                .withName("Test Game")
                .withPrice(new BigDecimal("9.99"))
                .withCurrency("EUR")
                .build();
        gameRepository.save(testGame);
    }

    @Nested
    @DisplayName("When getting shop games")
    class GettingShopGames {

        @Test
        @DisplayName("should return all active games")
        void shouldReturnAllActiveGames() {
            // Given
            Game game2 = aGame().withName("Another Game").build();
            gameRepository.save(game2);

            // When
            List<Game> shopGames = shopService.getShopGames();

            // Then
            assertEquals(2, shopGames.size());
        }

        @Test
        @DisplayName("should return empty list when no games")
        void shouldReturnEmptyListWhenNoGames() {
            // Given
            gameRepository.clear();

            // When
            List<Game> shopGames = shopService.getShopGames();

            // Then
            assertTrue(shopGames.isEmpty());
        }
    }

    @Nested
    @DisplayName("When getting owned games")
    class GettingOwnedGames {

        @Test
        @DisplayName("should return games with completed purchases")
        void shouldReturnGamesWithCompletedPurchases() {
            // Given
            GamePurchase purchase = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(testGame.getGameId())
                    .buildCompleted();
            purchaseRepository.save(purchase);

            // When
            List<Game> ownedGames = shopService.getOwnedGames(profileId);

            // Then
            assertEquals(1, ownedGames.size());
            assertEquals(testGame.getGameId(), ownedGames.get(0).getGameId());
        }

        @Test
        @DisplayName("should not return games with pending purchases")
        void shouldNotReturnGamesWithPendingPurchases() {
            // Given
            GamePurchase purchase = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(testGame.getGameId())
                    .build();
            purchaseRepository.save(purchase);

            // When
            List<Game> ownedGames = shopService.getOwnedGames(profileId);

            // Then
            assertTrue(ownedGames.isEmpty());
        }

        @Test
        @DisplayName("should return empty list when no purchases")
        void shouldReturnEmptyListWhenNoPurchases() {
            // When
            List<Game> ownedGames = shopService.getOwnedGames(profileId);

            // Then
            assertTrue(ownedGames.isEmpty());
        }

        @Test
        @DisplayName("should return multiple owned games")
        void shouldReturnMultipleOwnedGames() {
            // Given
            Game game2 = aGame().withName("Game 2").build();
            gameRepository.save(game2);

            GamePurchase purchase1 = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(testGame.getGameId())
                    .buildCompleted();
            GamePurchase purchase2 = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(game2.getGameId())
                    .buildCompleted();
            purchaseRepository.save(purchase1);
            purchaseRepository.save(purchase2);

            // When
            List<Game> ownedGames = shopService.getOwnedGames(profileId);

            // Then
            assertEquals(2, ownedGames.size());
        }
    }

    @Nested
    @DisplayName("When checking game ownership")
    class CheckingGameOwnership {

        @Test
        @DisplayName("should return true when game is owned")
        void shouldReturnTrueWhenGameIsOwned() {
            // Given
            GamePurchase purchase = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(testGame.getGameId())
                    .buildCompleted();
            purchaseRepository.save(purchase);

            // When
            boolean ownsGame = shopService.ownsGame(profileId, testGame.getGameId());

            // Then
            assertTrue(ownsGame);
        }

        @Test
        @DisplayName("should return false when game is not owned")
        void shouldReturnFalseWhenGameIsNotOwned() {
            // When
            boolean ownsGame = shopService.ownsGame(profileId, testGame.getGameId());

            // Then
            assertFalse(ownsGame);
        }

        @Test
        @DisplayName("should return false for pending purchase")
        void shouldReturnFalseForPendingPurchase() {
            // Given
            GamePurchase purchase = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(testGame.getGameId())
                    .build();
            purchaseRepository.save(purchase);

            // When
            boolean ownsGame = shopService.ownsGame(profileId, testGame.getGameId());

            // Then
            assertFalse(ownsGame);
        }
    }

    @Nested
    @DisplayName("When creating checkout sessions")
    class CreatingCheckoutSessions {

        @Test
        @DisplayName("should throw when Stripe is not configured")
        void shouldThrowWhenStripeIsNotConfigured() {
            // Given
            when(stripeConfig.isConfigured()).thenReturn(false);

            // Then
            assertThrows(StripeConfigurationException.class, () ->
                    shopService.createCheckoutSession(profileId, testGame.getGameId()));
        }

        @Test
        @DisplayName("should throw when game is already owned")
        void shouldThrowWhenGameIsAlreadyOwned() {
            // Given
            when(stripeConfig.isConfigured()).thenReturn(true);
            GamePurchase completedPurchase = aGamePurchase()
                    .withProfileId(profileId)
                    .withGameId(testGame.getGameId())
                    .buildCompleted();
            purchaseRepository.save(completedPurchase);

            // Then
            assertThrows(GameAlreadyOwnedException.class, () ->
                    shopService.createCheckoutSession(profileId, testGame.getGameId()));
        }
    }

    @Nested
    @DisplayName("When handling webhooks")
    class HandlingWebhooks {

        @Test
        @DisplayName("should skip webhook processing when Stripe is not configured")
        void shouldSkipWebhookProcessingWhenStripeIsNotConfigured() {
            // Given
            when(stripeConfig.isConfigured()).thenReturn(false);

            // When/Then
            assertDoesNotThrow(() ->
                    shopService.handleWebhookEvent("payload", "sig"));
        }
    }

    @Nested
    @DisplayName("When verifying checkout sessions")
    class VerifyingCheckoutSessions {

        @Test
        @DisplayName("should return false when Stripe is not configured")
        void shouldReturnFalseWhenStripeIsNotConfigured() {
            // Given
            when(stripeConfig.isConfigured()).thenReturn(false);

            // When
            boolean result = shopService.verifyCheckoutSession("session_123");

            // Then
            assertFalse(result);
        }
    }
}
