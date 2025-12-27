package be.kdg.ip3.arc.achievement;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Achievement Domain")
class AchievementDomainTest {

    @Nested
    @DisplayName("When creating achievements")
    class AchievementCreation {

        @Test
        @DisplayName("should create achievement with valid parameters")
        void shouldCreateAchievementWithValidParameters() {
            // Given
            ProfileId profileId = aProfileId();
            GameId gameId = aGameId();

            // When
            Achievement achievement = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .withAchievementCode("FIRST_WIN")
                    .withDescription("Won your first game!")
                    .build();

            // Then
            assertAll("achievement creation",
                    () -> assertNotNull(achievement.getId()),
                    () -> assertEquals(profileId, achievement.getProfileId()),
                    () -> assertEquals(gameId, achievement.getGameId()),
                    () -> assertEquals("FIRST_WIN", achievement.getAchievementCode()),
                    () -> assertEquals("Won your first game!", achievement.getDescription()),
                    () -> assertNotNull(achievement.getUnlockedAt())
            );
        }

        @Test
        @DisplayName("should normalize achievement code to uppercase")
        void shouldNormalizeAchievementCodeToUppercase() {
            // When
            Achievement achievement = anAchievement()
                    .withAchievementCode("first_win")
                    .build();

            // Then
            assertEquals("FIRST_WIN", achievement.getAchievementCode());
        }

        @Test
        @DisplayName("should trim achievement code")
        void shouldTrimAchievementCode() {
            // When
            Achievement achievement = anAchievement()
                    .withAchievementCode("  WINNER  ")
                    .build();

            // Then
            assertEquals("WINNER", achievement.getAchievementCode());
        }

        @Test
        @DisplayName("should reject null profile ID")
        void shouldRejectNullProfileId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Achievement(null, aGameId(), "CODE", "desc"));
        }

        @Test
        @DisplayName("should reject null game ID")
        void shouldRejectNullGameId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Achievement(aProfileId(), null, "CODE", "desc"));
        }

        @Test
        @DisplayName("should reject null achievement code")
        void shouldRejectNullAchievementCode() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Achievement(aProfileId(), aGameId(), null, "desc"));
        }

        @Test
        @DisplayName("should reject blank achievement code")
        void shouldRejectBlankAchievementCode() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Achievement(aProfileId(), aGameId(), "   ", "desc"));
        }

        @Test
        @DisplayName("should allow null description")
        void shouldAllowNullDescription() {
            // When
            Achievement achievement = new Achievement(aProfileId(), aGameId(), "CODE", null);

            // Then
            assertNull(achievement.getDescription());
        }
    }

    @Nested
    @DisplayName("When comparing achievements")
    class AchievementComparison {

        @Test
        @DisplayName("should be equal when IDs match")
        void shouldBeEqualWhenIdsMatch() {
            // Given
            Achievement achievement1 = anAchievement().build();
            
            // When
            Achievement achievement2 = Achievement.reconstruct(
                    achievement1.getId(),
                    achievement1.getProfileId(),
                    achievement1.getGameId(),
                    achievement1.getAchievementCode(),
                    achievement1.getDescription(),
                    achievement1.getUnlockedAt()
            );

            // Then
            assertEquals(achievement1, achievement2);
            assertEquals(achievement1.hashCode(), achievement2.hashCode());
        }

        @Test
        @DisplayName("should not be equal when IDs differ")
        void shouldNotBeEqualWhenIdsDiffer() {
            // Given
            ProfileId profileId = aProfileId();
            GameId gameId = aGameId();
            
            Achievement achievement1 = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .build();
            Achievement achievement2 = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .build();

            // Then
            assertNotEquals(achievement1, achievement2);
        }
    }

    @Nested
    @DisplayName("Achievement toString")
    class AchievementToString {

        @Test
        @DisplayName("should include relevant information in toString")
        void shouldIncludeRelevantInformationInToString() {
            // Given
            Achievement achievement = anAchievement()
                    .withAchievementCode("MASTER")
                    .build();

            // When
            String string = achievement.toString();

            // Then
            assertTrue(string.contains("Achievement"));
            assertTrue(string.contains("MASTER"));
        }
    }
}
