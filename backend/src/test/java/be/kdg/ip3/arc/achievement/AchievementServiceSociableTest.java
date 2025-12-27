package be.kdg.ip3.arc.achievement;

import be.kdg.ip3.arc.achievement.application.AchievementService;
import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.achievementstore.application.AchievementStoreService;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.testutil.InMemoryAchievementRepository;
import be.kdg.ip3.arc.testutil.InMemoryGameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Achievement Service")
class AchievementServiceSociableTest {

    private AchievementService achievementService;
    private InMemoryAchievementRepository achievementRepository;
    private InMemoryGameRepository gameRepository;
    private AchievementStoreService achievementStoreService;

    private ProfileId profileId;
    private GameId gameId;
    private Game testGame;

    @BeforeEach
    void setUp() {
        achievementRepository = new InMemoryAchievementRepository();
        gameRepository = new InMemoryGameRepository();
        achievementStoreService = mock(AchievementStoreService.class);
        
        achievementService = new AchievementService(
                achievementRepository,
                achievementStoreService,
                gameRepository
        );

        profileId = aProfileId();
        
        testGame = aGame()
                .withName("Test Game")
                .withAchievementDefinitions(List.of(
                        new AchievementDefinition("FIRST_WIN", "First Victory", "Win your first game", 50),
                        new AchievementDefinition("WINNING_STREAK", "On Fire", "Win 3 games in a row", 100)
                ))
                .build();
        gameRepository.save(testGame);
        gameId = testGame.getGameId();
    }

    @Nested
    @DisplayName("When unlocking achievements")
    class UnlockingAchievements {

        @Test
        @DisplayName("should unlock new achievement and persist it")
        void shouldUnlockNewAchievementAndPersistIt() {
            // When
            Achievement achievement = achievementService.unlockAchievement(
                    profileId,
                    gameId,
                    "FIRST_WIN",
                    "Won your first game!"
            );

            // Then
            assertNotNull(achievement);
            assertEquals("FIRST_WIN", achievement.getAchievementCode());
            assertEquals(profileId, achievement.getProfileId());
            assertEquals(gameId, achievement.getGameId());
            assertEquals(1, achievementRepository.count());
        }

        @Test
        @DisplayName("should award credits when unlocking achievement")
        void shouldAwardCreditsWhenUnlockingAchievement() {
            // When
            Achievement achievement = achievementService.unlockAchievement(
                    profileId,
                    gameId,
                    "FIRST_WIN",
                    "Won your first game!"
            );

            // Then
            verify(achievementStoreService).awardCredits(
                    eq(profileId),
                    eq(50),
                    contains("FIRST_WIN"),
                    eq(achievement.getId().id())
            );
        }

        @Test
        @DisplayName("should use custom credit reward from game definition")
        void shouldUseCustomCreditRewardFromGameDefinition() {
            // When
            achievementService.unlockAchievement(
                    profileId,
                    gameId,
                    "WINNING_STREAK",
                    "Won 3 in a row!"
            );

            // Then
            verify(achievementStoreService).awardCredits(
                    eq(profileId),
                    eq(100),
                    anyString(),
                    anyString()
            );
        }

        @Test
        @DisplayName("should not duplicate achievement")
        void shouldNotDuplicateAchievement() {
            // Given
            achievementService.unlockAchievement(profileId, gameId, "FIRST_WIN", "desc");

            // When
            Achievement duplicate = achievementService.unlockAchievement(
                    profileId, gameId, "FIRST_WIN", "desc");

            // Then
            assertNull(duplicate);
            assertEquals(1, achievementRepository.count());

            verify(achievementStoreService, times(1)).awardCredits(
                    any(), anyInt(), anyString(), anyString());
        }

        @Test
        @DisplayName("should handle credit award failure gracefully")
        void shouldHandleCreditAwardFailureGracefully() {
            // Given
            doThrow(new RuntimeException("Credit service unavailable"))
                    .when(achievementStoreService).awardCredits(any(), anyInt(), anyString(), anyString());

            // When
            Achievement achievement = achievementService.unlockAchievement(
                    profileId, gameId, "FIRST_WIN", "desc");

            // Then
            assertNotNull(achievement);
            assertEquals(1, achievementRepository.count());
        }

        @Test
        @DisplayName("should normalize achievement code case")
        void shouldNormalizeAchievementCodeCase() {
            // When
            achievementService.unlockAchievement(profileId, gameId, "first_win", "desc");

            // Then
            List<Achievement> achievements = achievementService.getAchievementsForProfile(profileId);
            assertEquals(1, achievements.size());
            assertEquals("FIRST_WIN", achievements.get(0).getAchievementCode());
        }
    }

    @Nested
    @DisplayName("When querying achievements")
    class QueryingAchievements {

        @Test
        @DisplayName("should get achievements for profile")
        void shouldGetAchievementsForProfile() {
            // Given
            achievementService.unlockAchievement(profileId, gameId, "FIRST_WIN", "desc");
            achievementService.unlockAchievement(profileId, gameId, "WINNING_STREAK", "desc");

            // When
            List<Achievement> achievements = achievementService.getAchievementsForProfile(profileId);

            // Then
            assertEquals(2, achievements.size());
        }

        @Test
        @DisplayName("should get achievements for profile and game")
        void shouldGetAchievementsForProfileAndGame() {
            // Given
            Game anotherGame = aGame().withName("Another Game").build();
            gameRepository.save(anotherGame);
            
            achievementService.unlockAchievement(profileId, gameId, "FIRST_WIN", "desc");
            achievementService.unlockAchievement(profileId, anotherGame.getGameId(), "FIRST_WIN", "desc");

            // When
            List<Achievement> achievementsForGame1 = achievementService.getAchievementsForProfileAndGame(
                    profileId, gameId);
            List<Achievement> achievementsForGame2 = achievementService.getAchievementsForProfileAndGame(
                    profileId, anotherGame.getGameId());

            // Then
            assertEquals(1, achievementsForGame1.size());
            assertEquals(1, achievementsForGame2.size());
        }

        @Test
        @DisplayName("should return empty list when profile has no achievements")
        void shouldReturnEmptyListWhenProfileHasNoAchievements() {
            // When
            List<Achievement> achievements = achievementService.getAchievementsForProfile(aProfileId());

            // Then
            assertTrue(achievements.isEmpty());
        }
    }

    @Nested
    @DisplayName("When checking achievement status")
    class CheckingAchievementStatus {

        @Test
        @DisplayName("should return true when achievement is unlocked")
        void shouldReturnTrueWhenAchievementIsUnlocked() {
            // Given
            achievementService.unlockAchievement(profileId, gameId, "FIRST_WIN", "desc");

            // When
            boolean isUnlocked = achievementService.isAchievementUnlocked(
                    profileId, gameId, "FIRST_WIN");

            // Then
            assertTrue(isUnlocked);
        }

        @Test
        @DisplayName("should return false when achievement is not unlocked")
        void shouldReturnFalseWhenAchievementIsNotUnlocked() {
            // When
            boolean isUnlocked = achievementService.isAchievementUnlocked(
                    profileId, gameId, "FIRST_WIN");

            // Then
            assertFalse(isUnlocked);
        }

        @Test
        @DisplayName("should check for correct game when determining unlock status")
        void shouldCheckForCorrectGameWhenDeterminingUnlockStatus() {
            // Given
            Game anotherGame = aGame().withName("Another Game").build();
            gameRepository.save(anotherGame);
            achievementService.unlockAchievement(profileId, gameId, "FIRST_WIN", "desc");

            // When
            boolean unlockedInOriginalGame = achievementService.isAchievementUnlocked(
                    profileId, gameId, "FIRST_WIN");
            boolean unlockedInOtherGame = achievementService.isAchievementUnlocked(
                    profileId, anotherGame.getGameId(), "FIRST_WIN");

            // Then
            assertTrue(unlockedInOriginalGame);
            assertFalse(unlockedInOtherGame);
        }
    }

    @Nested
    @DisplayName("Multiple profiles scenario")
    class MultipleProfilesScenario {

        @Test
        @DisplayName("should track achievements separately per profile")
        void shouldTrackAchievementsSeparatelyPerProfile() {
            // Given
            ProfileId profile1 = aProfileId();
            ProfileId profile2 = aProfileId();
            
            // When
            achievementService.unlockAchievement(profile1, gameId, "FIRST_WIN", "desc");
            achievementService.unlockAchievement(profile2, gameId, "FIRST_WIN", "desc");
            achievementService.unlockAchievement(profile2, gameId, "WINNING_STREAK", "desc");

            // Then
            assertEquals(1, achievementService.getAchievementsForProfile(profile1).size());
            assertEquals(2, achievementService.getAchievementsForProfile(profile2).size());
        }

        @Test
        @DisplayName("should allow same achievement for different profiles")
        void shouldAllowSameAchievementForDifferentProfiles() {
            // Given
            ProfileId profile1 = aProfileId();
            ProfileId profile2 = aProfileId();

            // When
            Achievement a1 = achievementService.unlockAchievement(profile1, gameId, "FIRST_WIN", "desc");
            Achievement a2 = achievementService.unlockAchievement(profile2, gameId, "FIRST_WIN", "desc");

            // Then
            assertNotNull(a1);
            assertNotNull(a2);
            assertEquals(2, achievementRepository.count());
        }
    }
}
