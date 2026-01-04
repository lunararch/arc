package be.kdg.ip3.arc.shop;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.domain.PurchaseStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GamePurchase Domain")
class GamePurchaseDomainTest {

    @Nested
    @DisplayName("When creating a game purchase")
    class PurchaseCreation {

        @Test
        @DisplayName("should create purchase with valid parameters")
        void shouldCreatePurchaseWithValidParameters() {
            // Given
            ProfileId profileId = aProfileId();
            GameId gameId = aGameId();
            BigDecimal amount = new BigDecimal("9.99");
            String sessionId = "cs_test_session_123";

            // When
            GamePurchase purchase = GamePurchase.create(profileId, gameId, amount, "EUR", sessionId);

            // Then
            assertAll("purchase creation",
                    () -> assertNotNull(purchase.getId()),
                    () -> assertEquals(profileId, purchase.getProfileId()),
                    () -> assertEquals(gameId, purchase.getGameId()),
                    () -> assertEquals(amount, purchase.getAmount()),
                    () -> assertEquals("EUR", purchase.getCurrency()),
                    () -> assertEquals(PurchaseStatus.PENDING, purchase.getStatus()),
                    () -> assertEquals(sessionId, purchase.getStripeSessionId()),
                    () -> assertNull(purchase.getStripePaymentIntentId()),
                    () -> assertNotNull(purchase.getCreatedAt()),
                    () -> assertNull(purchase.getCompletedAt()),
                    () -> assertFalse(purchase.isCompleted())
            );
        }

        @Test
        @DisplayName("should normalize currency to uppercase")
        void shouldNormalizeCurrencyToUppercase() {
            // When
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("10.00"), "eur", "session_123");

            // Then
            assertEquals("EUR", purchase.getCurrency());
        }

        @Test
        @DisplayName("should reject null profile ID")
        void shouldRejectNullProfileId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GamePurchase.create(null, aGameId(), new BigDecimal("10.00"), "EUR", "session"));
        }

        @Test
        @DisplayName("should reject null game ID")
        void shouldRejectNullGameId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GamePurchase.create(aProfileId(), null, new BigDecimal("10.00"), "EUR", "session"));
        }

        @Test
        @DisplayName("should reject null amount")
        void shouldRejectNullAmount() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GamePurchase.create(aProfileId(), aGameId(), null, "EUR", "session"));
        }

        @Test
        @DisplayName("should reject negative amount")
        void shouldRejectNegativeAmount() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GamePurchase.create(aProfileId(), aGameId(), new BigDecimal("-1.00"), "EUR", "session"));
        }

        @Test
        @DisplayName("should accept zero amount (free games)")
        void shouldAcceptZeroAmount() {
            // When
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), BigDecimal.ZERO, "EUR", "session");

            // Then
            assertEquals(BigDecimal.ZERO, purchase.getAmount());
        }

        @Test
        @DisplayName("should reject null currency")
        void shouldRejectNullCurrency() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GamePurchase.create(aProfileId(), aGameId(), new BigDecimal("10.00"), null, "session"));
        }

        @Test
        @DisplayName("should reject blank currency")
        void shouldRejectBlankCurrency() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GamePurchase.create(aProfileId(), aGameId(), new BigDecimal("10.00"), "   ", "session"));
        }
    }

    @Nested
    @DisplayName("When completing a purchase")
    class PurchaseCompletion {

        @Test
        @DisplayName("should complete pending purchase")
        void shouldCompletePendingPurchase() {
            // Given
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("9.99"), "EUR", "session_123");
            String paymentIntentId = "pi_test_123";

            // When
            purchase.complete(paymentIntentId);

            // Then
            assertAll("purchase completion",
                    () -> assertEquals(PurchaseStatus.COMPLETED, purchase.getStatus()),
                    () -> assertEquals(paymentIntentId, purchase.getStripePaymentIntentId()),
                    () -> assertNotNull(purchase.getCompletedAt()),
                    () -> assertTrue(purchase.isCompleted())
            );
        }

        @Test
        @DisplayName("should reject completing non-pending purchase")
        void shouldRejectCompletingNonPendingPurchase() {
            // Given
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("9.99"), "EUR", "session_123");
            purchase.complete("pi_123");

            // Then
            assertThrows(IllegalStateException.class, () -> purchase.complete("pi_456"));
        }

        @Test
        @DisplayName("should reject completing failed purchase")
        void shouldRejectCompletingFailedPurchase() {
            // Given
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("9.99"), "EUR", "session_123");
            purchase.fail();

            // Then
            assertThrows(IllegalStateException.class, () -> purchase.complete("pi_123"));
        }
    }

    @Nested
    @DisplayName("When failing a purchase")
    class PurchaseFailure {

        @Test
        @DisplayName("should fail pending purchase")
        void shouldFailPendingPurchase() {
            // Given
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("9.99"), "EUR", "session_123");

            // When
            purchase.fail();

            // Then
            assertEquals(PurchaseStatus.FAILED, purchase.getStatus());
            assertFalse(purchase.isCompleted());
        }

        @Test
        @DisplayName("should reject failing non-pending purchase")
        void shouldRejectFailingNonPendingPurchase() {
            // Given
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("9.99"), "EUR", "session_123");
            purchase.complete("pi_123");

            // Then
            assertThrows(IllegalStateException.class, purchase::fail);
        }

        @Test
        @DisplayName("should reject failing already failed purchase")
        void shouldRejectFailingAlreadyFailedPurchase() {
            // Given
            GamePurchase purchase = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("9.99"), "EUR", "session_123");
            purchase.fail();

            // Then
            assertThrows(IllegalStateException.class, purchase::fail);
        }
    }

    @Nested
    @DisplayName("When reconstructing a purchase")
    class PurchaseReconstruction {

        @Test
        @DisplayName("should reconstruct completed purchase with all fields")
        void shouldReconstructCompletedPurchaseWithAllFields() {
            // Given
            GamePurchase original = GamePurchase.create(
                    aProfileId(), aGameId(), new BigDecimal("19.99"), "USD", "session_abc");
            original.complete("pi_completed");

            // When
            GamePurchase reconstructed = GamePurchase.reconstruct(
                    original.getId(),
                    original.getProfileId(),
                    original.getGameId(),
                    original.getAmount(),
                    original.getCurrency(),
                    original.getStatus(),
                    original.getStripeSessionId(),
                    original.getStripePaymentIntentId(),
                    original.getCreatedAt(),
                    original.getCompletedAt()
            );

            // Then
            assertAll("reconstructed purchase",
                    () -> assertEquals(original.getId(), reconstructed.getId()),
                    () -> assertEquals(original.getProfileId(), reconstructed.getProfileId()),
                    () -> assertEquals(original.getGameId(), reconstructed.getGameId()),
                    () -> assertEquals(original.getAmount(), reconstructed.getAmount()),
                    () -> assertEquals(original.getCurrency(), reconstructed.getCurrency()),
                    () -> assertEquals(original.getStatus(), reconstructed.getStatus()),
                    () -> assertEquals(original.getStripeSessionId(), reconstructed.getStripeSessionId()),
                    () -> assertEquals(original.getStripePaymentIntentId(), reconstructed.getStripePaymentIntentId()),
                    () -> assertEquals(original.getCreatedAt(), reconstructed.getCreatedAt()),
                    () -> assertEquals(original.getCompletedAt(), reconstructed.getCompletedAt())
            );
        }
    }
}
