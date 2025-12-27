package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Game Domain")
class GameDomainTest {

    @Nested
    @DisplayName("When creating a game")
    class GameCreation {

        @Test
        @DisplayName("should create game with valid parameters")
        void shouldCreateGameWithValidParameters() {
            // When
            Game game = aGame()
                    .withName("Chess")
                    .withDescription("Classic chess game")
                    .withVersion("1.0.0")
                    .withGameUrl("https://chess.example.com")
                    .build();

            // Then
            assertAll("game creation",
                    () -> assertNotNull(game.getGameId()),
                    () -> assertEquals("Chess", game.getName()),
                    () -> assertEquals("Classic chess game", game.getDescription()),
                    () -> assertEquals("1.0.0", game.getVersion()),
                    () -> assertEquals(GameStatus.ACTIVE, game.getStatus()),
                    () -> assertNotNull(game.getRegisteredAt()),
                    () -> assertNotNull(game.getLastHeartbeat())
            );
        }

        @Test
        @DisplayName("should trim whitespace from name")
        void shouldTrimWhitespaceFromName() {
            // When
            Game game = Game.create(
                    "  Chess  ",
                    "Description",
                    "1.0.0",
                    null,
                    "https://example.com",
                    null,
                    null,
                    null
            );

            // Then
            assertEquals("Chess", game.getName());
        }

        @Test
        @DisplayName("should use default price and currency when not provided")
        void shouldUseDefaultPriceAndCurrencyWhenNotProvided() {
            // When
            Game game = aGame().build();

            // Then
            assertEquals(Game.DEFAULT_PRICE, game.getPrice());
            assertEquals(Game.DEFAULT_CURRENCY, game.getCurrency());
        }

        @Test
        @DisplayName("should accept custom price and currency")
        void shouldAcceptCustomPriceAndCurrency() {
            // When
            Game game = aGame()
                    .withPrice(new BigDecimal("19.99"))
                    .withCurrency("USD")
                    .build();

            // Then
            assertEquals(new BigDecimal("19.99"), game.getPrice());
            assertEquals("USD", game.getCurrency());
        }

        @Test
        @DisplayName("should reject null name")
        void shouldRejectNullName() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create(null, "desc", "1.0", null, "https://a.com", null, null, null));
        }

        @Test
        @DisplayName("should reject blank name")
        void shouldRejectBlankName() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create("   ", "desc", "1.0", null, "https://a.com", null, null, null));
        }

        @Test
        @DisplayName("should reject name longer than 100 characters")
        void shouldRejectNameLongerThan100Characters() {
            // Given
            String longName = "A".repeat(101);

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create(longName, "desc", "1.0", null, "https://a.com", null, null, null));
        }

        @Test
        @DisplayName("should reject null version")
        void shouldRejectNullVersion() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create("Name", "desc", null, null, "https://a.com", null, null, null));
        }

        @Test
        @DisplayName("should reject null game URL")
        void shouldRejectNullGameUrl() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create("Name", "desc", "1.0", null, null, null, null, null));
        }

        @Test
        @DisplayName("should reject invalid game URL format")
        void shouldRejectInvalidGameUrlFormat() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create("Name", "desc", "1.0", null, "not-a-url", null, null, null));
        }

        @Test
        @DisplayName("should reject invalid icon URL format")
        void shouldRejectInvalidIconUrlFormat() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create("Name", "desc", "1.0", "not-a-url", "https://a.com", null, null, null));
        }

        @Test
        @DisplayName("should reject negative price")
        void shouldRejectNegativePrice() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Game.create("Name", "desc", "1.0", null, "https://a.com", null, new BigDecimal("-1"), "EUR"));
        }
    }

    @Nested
    @DisplayName("When managing game status")
    class GameStatusManagement {

        @Test
        @DisplayName("should deactivate game")
        void shouldDeactivateGame() {
            // Given
            Game game = aGame().build();
            assertEquals(GameStatus.ACTIVE, game.getStatus());

            // When
            game.deactivate();

            // Then
            assertEquals(GameStatus.INACTIVE, game.getStatus());
        }

        @Test
        @DisplayName("should update heartbeat and set status to active")
        void shouldUpdateHeartbeatAndSetStatusToActive() {
            // Given
            Game game = aGame().build();
            game.deactivate();
            assertEquals(GameStatus.INACTIVE, game.getStatus());

            // When
            game.updateHeartbeat();

            // Then
            assertEquals(GameStatus.ACTIVE, game.getStatus());
            assertNotNull(game.getLastHeartbeat());
        }

        @Test
        @DisplayName("should report game as online when active with recent heartbeat")
        void shouldReportGameAsOnlineWhenActiveWithRecentHeartbeat() {
            // Given
            Game game = aGame().build();

            // Then
            assertTrue(game.isOnline());
        }

        @Test
        @DisplayName("should report game as offline when inactive")
        void shouldReportGameAsOfflineWhenInactive() {
            // Given
            Game game = aGame().build();
            game.deactivate();

            // Then
            assertFalse(game.isOnline());
        }
    }

    @Nested
    @DisplayName("When updating game details")
    class UpdatingGameDetails {

        @Test
        @DisplayName("should update description, version, and URLs")
        void shouldUpdateDescriptionVersionAndUrls() {
            // Given
            Game game = aGame()
                    .withDescription("Old description")
                    .withVersion("1.0.0")
                    .build();

            // When
            game.updateDetails(
                    "New description",
                    "2.0.0",
                    "https://new-icon.com/icon.png",
                    "https://new-game.com",
                    null
            );

            // Then
            assertEquals("New description", game.getDescription());
            assertEquals("2.0.0", game.getVersion());
            assertEquals("https://new-icon.com/icon.png", game.getIconUrl());
            assertEquals("https://new-game.com", game.getGameUrl());
        }

        @Test
        @DisplayName("should reject update with null version")
        void shouldRejectUpdateWithNullVersion() {
            // Given
            Game game = aGame().build();

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    game.updateDetails("desc", null, null, "https://x.com", null));
        }

        @Test
        @DisplayName("should reject update with invalid game URL")
        void shouldRejectUpdateWithInvalidGameUrl() {
            // Given
            Game game = aGame().build();

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    game.updateDetails("desc", "1.0", null, "invalid-url", null));
        }
    }

    @Nested
    @DisplayName("When managing achievement definitions")
    class AchievementDefinitionsManagement {

        @Test
        @DisplayName("should store achievement definitions")
        void shouldStoreAchievementDefinitions() {
            // Given
            List<AchievementDefinition> definitions = List.of(
                    new AchievementDefinition("FIRST_WIN", "First Victory", "Win your first game"),
                    new AchievementDefinition("WINNING_STREAK", "On Fire", "Win 3 games in a row", 100)
            );

            // When
            Game game = aGame()
                    .withAchievementDefinitions(definitions)
                    .build();

            // Then
            assertEquals(2, game.getAchievementDefinitions().size());
        }

        @Test
        @DisplayName("should return immutable list of achievement definitions")
        void shouldReturnImmutableListOfAchievementDefinitions() {
            // Given
            Game game = aGame()
                    .withAchievementDefinitions(List.of(
                            new AchievementDefinition("TEST", "Test", "Test")
                    ))
                    .build();

            // Then
            assertThrows(UnsupportedOperationException.class, () ->
                    game.getAchievementDefinitions().add(new AchievementDefinition("NEW", "New", "New")));
        }
    }
}
