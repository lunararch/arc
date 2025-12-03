package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Game Domain")
class GameDomainTest {

    private Game createInactiveGame() {
        return Game.reconstruct(
                GameId.generate(),
                "Test Game",
                "Description",
                "1.0.0",
                null,
                "https://example.com/game",
                GameStatus.INACTIVE,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusMinutes(1),
                null
        );
    }

    @Nested
    @DisplayName("Game creation")
    class GameCreationTests {

        @Test
        @DisplayName("with valid parameters creates successfully")
        void withValidParameters_createsSuccessfully() {
            Game game = Game.create(
                    "Tic Tac Toe",
                    "A classic game",
                    "1.0.0",
                    "https://example.com/icon.png",
                    "https://example.com/game"
            );

            assertThat(game.getGameId()).isNotNull();
            assertThat(game.getName()).isEqualTo("Tic Tac Toe");
            assertThat(game.getDescription()).isEqualTo("A classic game");
            assertThat(game.getVersion()).isEqualTo("1.0.0");
            assertThat(game.getIconUrl()).isEqualTo("https://example.com/icon.png");
            assertThat(game.getGameUrl()).isEqualTo("https://example.com/game");
            assertThat(game.getStatus()).isEqualTo(GameStatus.ACTIVE);
            assertThat(game.getRegisteredAt()).isNotNull();
            assertThat(game.getLastHeartbeat()).isNotNull();
        }

        @Test
        @DisplayName("reconstruct recreates game with all fields")
        void reconstruct_recreatesGameWithAllFields() {
            GameId gameId = GameId.of("game-123");
            LocalDateTime registeredAt = LocalDateTime.now().minusDays(5);
            LocalDateTime lastHeartbeat = LocalDateTime.now().minusMinutes(1);
            List<String> achievements = List.of("First Win", "Master");

            Game game = Game.reconstruct(
                    gameId,
                    "Reconstructed Game",
                    "Description",
                    "1.5.0",
                    "https://icon.com",
                    "https://game.com",
                    GameStatus.ACTIVE,
                    registeredAt,
                    lastHeartbeat,
                    achievements
            );

            assertThat(game.getGameId()).isEqualTo(gameId);
            assertThat(game.getName()).isEqualTo("Reconstructed Game");
            assertThat(game.getDescription()).isEqualTo("Description");
            assertThat(game.getVersion()).isEqualTo("1.5.0");
            assertThat(game.getIconUrl()).isEqualTo("https://icon.com");
            assertThat(game.getGameUrl()).isEqualTo("https://game.com");
            assertThat(game.getStatus()).isEqualTo(GameStatus.ACTIVE);
            assertThat(game.getRegisteredAt()).isEqualTo(registeredAt);
            assertThat(game.getLastHeartbeat()).isEqualTo(lastHeartbeat);
            assertThat(game.getAchievements()).containsExactlyInAnyOrderElementsOf(achievements);
        }
    }

    @Nested
    @DisplayName("Game heartbeat")
    class GameHeartbeatTests {

        @Test
        @DisplayName("updateHeartbeat updates last heartbeat and status")
        void updateHeartbeat_updatesLastHeartbeatAndStatus() {
            Game game = createInactiveGame();
            LocalDateTime oldHeartbeat = game.getLastHeartbeat();

            game.updateHeartbeat();

            assertThat(game.getLastHeartbeat()).isAfterOrEqualTo(oldHeartbeat);
            assertThat(game.getStatus()).isEqualTo(GameStatus.ACTIVE);
        }

        @Test
        @DisplayName("heartbeatTimeoutMinutes is configured correctly")
        void heartbeatTimeoutMinutes_isConfiguredCorrectly() {
            assertThat(Game.HEARTBEAT_TIMEOUT_MINUTES).isEqualTo(5);
        }
    }

    @Nested
    @DisplayName("Game status")
    class GameStatusTests {

        @Test
        @DisplayName("deactivate changes status to inactive")
        void deactivate_changesStatusToInactive() {
            Game game = Game.create(
                    "Test Game",
                    "Description",
                    "1.0.0",
                    null,
                    "https://example.com/game"
            );

            game.deactivate();

            assertThat(game.getStatus()).isEqualTo(GameStatus.INACTIVE);
        }
    }

    @Nested
    @DisplayName("Game online status")
    class GameOnlineStatusTests {

        @Test
        @DisplayName("isOnline when active and recent heartbeat returns true")
        void isOnline_whenActiveAndRecentHeartbeat_returnsTrue() {
            Game game = Game.create(
                    "Test Game",
                    "Description",
                    "1.0.0",
                    null,
                    "https://example.com/game"
            );

            assertThat(game.isOnline()).isTrue();
        }

        @Test
        @DisplayName("isOnline when inactive returns false")
        void isOnline_whenInactive_returnsFalse() {
            Game game = Game.create(
                    "Test Game",
                    "Description",
                    "1.0.0",
                    null,
                    "https://example.com/game"
            );
            game.deactivate();

            assertThat(game.isOnline()).isFalse();
        }

        @Test
        @DisplayName("isOnline when heartbeat expired returns false")
        void isOnline_whenHeartbeatExpired_returnsFalse() {
            Game game = Game.reconstruct(
                    GameId.generate(),
                    "Test Game",
                    "Description",
                    "1.0.0",
                    null,
                    "https://example.com/game",
                    GameStatus.ACTIVE,
                    LocalDateTime.now().minusDays(1),
                    LocalDateTime.now().minusMinutes(10),
                    null
            );

            assertThat(game.isOnline()).isFalse();
        }
    }

    @Nested
    @DisplayName("Game update details")
    class GameUpdateDetailsTests {

        @Test
        @DisplayName("updateDetails updates all fields")
        void updateDetails_updatesAllFields() {
            Game game = Game.create(
                    "Test Game",
                    "Old description",
                    "1.0.0",
                    "https://old-icon.com",
                    "https://old-game.com"
            );

            List<String> achievements = List.of("Achievement 1", "Achievement 2");
            game.updateDetails(
                    "New description",
                    "2.0.0",
                    "https://new-icon.com",
                    "https://new-game.com",
                    achievements
            );

            assertThat(game.getDescription()).isEqualTo("New description");
            assertThat(game.getVersion()).isEqualTo("2.0.0");
            assertThat(game.getIconUrl()).isEqualTo("https://new-icon.com");
            assertThat(game.getGameUrl()).isEqualTo("https://new-game.com");
            assertThat(game.getAchievements()).containsExactlyInAnyOrderElementsOf(achievements);
        }
    }

    @Nested
    @DisplayName("GameId")
    class GameIdTests {

        @Test
        @DisplayName("generate creates unique id")
        void generate_createsUniqueId() {
            GameId id1 = GameId.generate();
            GameId id2 = GameId.generate();

            assertThat(id1).isNotEqualTo(id2);
            assertThat(id1.value()).isNotBlank();
            assertThat(id2.value()).isNotBlank();
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t", "\n"})
        @DisplayName("with invalid value throws exception")
        void withInvalidValue_throwsException(String value) {
            assertThatThrownBy(() -> GameId.of(value))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Game ID cannot be null or blank");
        }

        @Test
        @DisplayName("toString returns value")
        void toString_returnsValue() {
            GameId gameId = GameId.of("game-123");

            assertThat(gameId.toString()).isEqualTo("game-123");
        }
    }
}
