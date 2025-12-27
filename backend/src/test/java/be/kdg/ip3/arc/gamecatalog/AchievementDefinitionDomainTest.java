package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Achievement Definition Domain")
class AchievementDefinitionDomainTest {

    @Nested
    @DisplayName("When creating achievement definitions")
    class AchievementDefinitionCreation {

        @Test
        @DisplayName("should create definition with default credit reward")
        void shouldCreateDefinitionWithDefaultCreditReward() {
            // When
            AchievementDefinition definition = new AchievementDefinition(
                    "FIRST_WIN",
                    "First Victory",
                    "Win your first game"
            );

            // Then
            assertEquals("FIRST_WIN", definition.getCode());
            assertEquals("First Victory", definition.getName());
            assertEquals("Win your first game", definition.getDescription());
            assertEquals(50, definition.getCreditReward());
        }

        @Test
        @DisplayName("should create definition with custom credit reward")
        void shouldCreateDefinitionWithCustomCreditReward() {
            // When
            AchievementDefinition definition = new AchievementDefinition(
                    "MASTER",
                    "Game Master",
                    "Win 100 games",
                    500
            );

            // Then
            assertEquals(500, definition.getCreditReward());
        }

        @Test
        @DisplayName("should normalize code to uppercase")
        void shouldNormalizeCodeToUppercase() {
            // When
            AchievementDefinition definition = new AchievementDefinition(
                    "first_win",
                    "First Win",
                    "desc"
            );

            // Then
            assertEquals("FIRST_WIN", definition.getCode());
        }

        @Test
        @DisplayName("should trim code and name")
        void shouldTrimCodeAndName() {
            // When
            AchievementDefinition definition = new AchievementDefinition(
                    "  CODE  ",
                    "  Name  ",
                    "  Description  "
            );

            // Then
            assertEquals("CODE", definition.getCode());
            assertEquals("Name", definition.getName());
            assertEquals("Description", definition.getDescription());
        }

        @Test
        @DisplayName("should use code as name when name is null")
        void shouldUseCodeAsNameWhenNameIsNull() {
            // When
            AchievementDefinition definition = new AchievementDefinition(
                    "WINNER",
                    null,
                    "desc"
            );

            // Then
            assertEquals("WINNER", definition.getName());
        }

        @Test
        @DisplayName("should use empty string when description is null")
        void shouldUseEmptyStringWhenDescriptionIsNull() {
            // When
            AchievementDefinition definition = new AchievementDefinition(
                    "CODE",
                    "Name",
                    null
            );

            // Then
            assertEquals("", definition.getDescription());
        }

        @Test
        @DisplayName("should reject null code")
        void shouldRejectNullCode() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new AchievementDefinition(null, "Name", "desc"));
        }

        @Test
        @DisplayName("should reject blank code")
        void shouldRejectBlankCode() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new AchievementDefinition("   ", "Name", "desc"));
        }

        @Test
        @DisplayName("should reject negative credit reward")
        void shouldRejectNegativeCreditReward() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new AchievementDefinition("CODE", "Name", "desc", -1));
        }
    }

    @Nested
    @DisplayName("When comparing achievement definitions")
    class AchievementDefinitionComparison {

        @Test
        @DisplayName("should be equal when codes match")
        void shouldBeEqualWhenCodesMatch() {
            // Given
            AchievementDefinition def1 = new AchievementDefinition("CODE", "Name1", "Desc1");
            AchievementDefinition def2 = new AchievementDefinition("CODE", "Name2", "Desc2");

            // Then
            assertEquals(def1, def2);
            assertEquals(def1.hashCode(), def2.hashCode());
        }

        @Test
        @DisplayName("should not be equal when codes differ")
        void shouldNotBeEqualWhenCodesDiffer() {
            // Given
            AchievementDefinition def1 = new AchievementDefinition("CODE1", "Name", "Desc");
            AchievementDefinition def2 = new AchievementDefinition("CODE2", "Name", "Desc");

            // Then
            assertNotEquals(def1, def2);
        }
    }

    @Nested
    @DisplayName("Achievement definition toString")
    class AchievementDefinitionToString {

        @Test
        @DisplayName("should include all relevant fields")
        void shouldIncludeAllRelevantFields() {
            // Given
            AchievementDefinition definition = new AchievementDefinition(
                    "MASTER",
                    "Game Master",
                    "Description",
                    100
            );

            // When
            String string = definition.toString();

            // Then
            assertTrue(string.contains("MASTER"));
            assertTrue(string.contains("Game Master"));
            assertTrue(string.contains("100"));
        }
    }
}
