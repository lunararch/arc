package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Value Object IDs")
class ValueObjectIdTest {

    @Nested
    @DisplayName("LobbyId")
    class LobbyIdTests {

        @Test
        @DisplayName("should generate unique IDs")
        void shouldGenerateUniqueIds() {
            // When
            LobbyId id1 = LobbyId.generate();
            LobbyId id2 = LobbyId.generate();

            // Then
            assertNotEquals(id1, id2);
        }

        @Test
        @DisplayName("should create from string")
        void shouldCreateFromString() {
            // When
            LobbyId id = LobbyId.of("lobby-123");

            // Then
            assertEquals("lobby-123", id.id());
        }

        @Test
        @DisplayName("should have consistent prefix")
        void shouldHaveConsistentPrefix() {
            // When
            LobbyId id = LobbyId.generate();

            // Then
            assertTrue(id.id().startsWith("lobby-"));
        }

        @Test
        @DisplayName("should reject null")
        void shouldRejectNull() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    LobbyId.of(null));
        }

        @Test
        @DisplayName("should be equal when IDs match")
        void shouldBeEqualWhenIdsMatch() {
            // Given
            LobbyId id1 = LobbyId.of("lobby-abc");
            LobbyId id2 = LobbyId.of("lobby-abc");

            // Then
            assertEquals(id1, id2);
            assertEquals(id1.hashCode(), id2.hashCode());
        }
    }

    @Nested
    @DisplayName("GameId")
    class GameIdTests {

        @Test
        @DisplayName("should generate unique IDs")
        void shouldGenerateUniqueIds() {
            // When
            GameId id1 = GameId.generate();
            GameId id2 = GameId.generate();

            // Then
            assertNotEquals(id1, id2);
        }

        @Test
        @DisplayName("should create from string")
        void shouldCreateFromString() {
            // When
            GameId id = GameId.of("game-456");

            // Then
            assertEquals("game-456", id.id());
        }

        @Test
        @DisplayName("should reject null")
        void shouldRejectNull() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GameId.of(null));
        }

        @Test
        @DisplayName("should reject blank")
        void shouldRejectBlank() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    GameId.of("   "));
        }

        @Test
        @DisplayName("should use id in toString")
        void shouldUseIdInToString() {
            // Given
            GameId id = GameId.of("my-game-id");

            // Then
            assertEquals("my-game-id", id.toString());
        }
    }

    @Nested
    @DisplayName("ProfileId")
    class ProfileIdTests {

        @Test
        @DisplayName("should generate unique IDs")
        void shouldGenerateUniqueIds() {
            // When
            ProfileId id1 = ProfileId.generate();
            ProfileId id2 = ProfileId.generate();

            // Then
            assertNotEquals(id1, id2);
        }

        @Test
        @DisplayName("should have consistent prefix")
        void shouldHaveConsistentPrefix() {
            // When
            ProfileId id = ProfileId.generate();

            // Then
            assertTrue(id.id().startsWith("profile-"));
        }

        @Test
        @DisplayName("should create from string")
        void shouldCreateFromString() {
            // When
            ProfileId id = ProfileId.of("user-789");

            // Then
            assertEquals("user-789", id.id());
        }

        @Test
        @DisplayName("should reject null")
        void shouldRejectNull() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    ProfileId.of(null));
        }

        @Test
        @DisplayName("should detect AI player - exact match")
        void shouldDetectAiPlayerExactMatch() {
            // Given
            ProfileId aiId = ProfileId.of("AI");

            // Then
            assertTrue(aiId.isAiPlayer());
            assertFalse(aiId.isHumanPlayer());
        }

        @Test
        @DisplayName("should detect AI player - case insensitive")
        void shouldDetectAiPlayerCaseInsensitive() {
            // Then
            assertTrue(ProfileId.of("ai").isAiPlayer());
            assertTrue(ProfileId.of("Ai").isAiPlayer());
            assertTrue(ProfileId.of("aI").isAiPlayer());
        }

        @Test
        @DisplayName("should detect AI player - with prefixes")
        void shouldDetectAiPlayerWithPrefixes() {
            // Then
            assertTrue(ProfileId.of("AI-easy").isAiPlayer());
            assertTrue(ProfileId.of("AI_hard").isAiPlayer());
            assertTrue(ProfileId.of("game-AI-bot").isAiPlayer());
            assertTrue(ProfileId.of("player-AI").isAiPlayer());
        }

        @Test
        @DisplayName("should identify human players")
        void shouldIdentifyHumanPlayers() {
            // Then
            assertTrue(ProfileId.of("profile-123").isHumanPlayer());
            assertTrue(ProfileId.of("john_doe").isHumanPlayer());
            assertTrue(ProfileId.of("PLAYER1").isHumanPlayer());
            assertFalse(ProfileId.of("profile-123").isAiPlayer());
        }

        @Test
        @DisplayName("should filter human players from set")
        void shouldFilterHumanPlayersFromSet() {
            // Given
            java.util.Set<ProfileId> allPlayers = java.util.Set.of(
                    ProfileId.of("human1"),
                    ProfileId.of("AI"),
                    ProfileId.of("human2"),
                    ProfileId.of("AI-bot")
            );

            // When
            java.util.Set<ProfileId> humanPlayers = ProfileId.filterHumanPlayers(allPlayers);

            // Then
            assertEquals(2, humanPlayers.size());
            assertTrue(humanPlayers.stream().allMatch(ProfileId::isHumanPlayer));
        }

        @Test
        @DisplayName("should return empty set for null input")
        void shouldReturnEmptySetForNullInput() {
            // When
            java.util.Set<ProfileId> result = ProfileId.filterHumanPlayers(null);

            // Then
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("should return empty set for empty input")
        void shouldReturnEmptySetForEmptyInput() {
            // When
            java.util.Set<ProfileId> result = ProfileId.filterHumanPlayers(java.util.Set.of());

            // Then
            assertTrue(result.isEmpty());
        }
    }
}
