package be.kdg.ip3.arc.statistics;

import be.kdg.ip3.arc.achievement.application.AchievementService;
import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.statistics.api.dto.AchievementDetailDto;
import be.kdg.ip3.arc.statistics.api.dto.GameAchievementsDto;
import be.kdg.ip3.arc.statistics.api.dto.GameStatsDto;
import be.kdg.ip3.arc.statistics.api.dto.PlayerStatsDto;
import be.kdg.ip3.arc.statistics.application.StatisticsService;
import be.kdg.ip3.arc.testutil.InMemoryAchievementRepository;
import be.kdg.ip3.arc.testutil.InMemoryGameRepository;
import be.kdg.ip3.arc.testutil.InMemoryLobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Statistics Service")
class StatisticsServiceSociableTest {

    private StatisticsService statisticsService;
    private InMemoryLobbyRepository lobbyRepository;
    private InMemoryAchievementRepository achievementRepository;
    private InMemoryGameRepository gameRepository;
    private AchievementService achievementService;
    private GameCatalogService gameCatalogService;
    private ProfileService profileService;

    private ProfileId profileId;
    private Profile profile;
    private Game testGame;
    private GameId gameId;

    @BeforeEach
    void setUp() {
        lobbyRepository = new InMemoryLobbyRepository();
        achievementRepository = new InMemoryAchievementRepository();
        gameRepository = new InMemoryGameRepository();
        
        achievementService = mock(AchievementService.class);
        gameCatalogService = mock(GameCatalogService.class);
        profileService = mock(ProfileService.class);

        statisticsService = new StatisticsService(
                lobbyRepository,
                achievementService,
                gameCatalogService,
                profileService
        );

        profileId = aProfileId();
        profile = aProfile()
                .withUsername("testplayer")
                .withDisplayName("Test Player")
                .build();
        
        testGame = aGame()
                .withName("Chess")
                .withAchievementDefinitions(List.of(
                        new AchievementDefinition("FIRST_WIN", "First Victory", "Win your first game", 50),
                        new AchievementDefinition("WINNING_STREAK", "On Fire", "Win 3 in a row", 100)
                ))
                .build();
        gameId = testGame.getGameId();
        gameRepository.save(testGame);

        when(profileService.getProfileById(any())).thenReturn(profile);
        when(achievementService.getAchievementsForProfile(any())).thenReturn(List.of());
        when(achievementService.getAchievementsForProfileAndGame(any(), any())).thenReturn(List.of());
    }

    @Nested
    @DisplayName("When getting player stats")
    class GettingPlayerStats {

        @Test
        @DisplayName("should return stats for player with no games")
        void shouldReturnStatsForPlayerWithNoGames() {
            // When
            PlayerStatsDto stats = statisticsService.getStatsForProfile(profileId);

            // Then
            assertAll("empty player stats",
                    () -> assertEquals(profileId.id(), stats.profileId()),
                    () -> assertEquals("testplayer", stats.username()),
                    () -> assertEquals(0, stats.totalWins()),
                    () -> assertEquals(0, stats.totalLosses()),
                    () -> assertEquals(0, stats.totalDraws()),
                    () -> assertEquals(0, stats.totalAchievements()),
                    () -> assertEquals(0, stats.gamesWithActivity()),
                    () -> assertTrue(stats.gameStats().isEmpty())
            );
        }

        @Test
        @DisplayName("should return stats for player with wins")
        void shouldReturnStatsForPlayerWithWins() {
            // Given
            createCompletedLobby(profileId, aProfileId(), gameId, profileId);

            // When
            PlayerStatsDto stats = statisticsService.getStatsForProfile(profileId);

            // Then
            assertEquals(1, stats.totalWins());
            assertEquals(0, stats.totalLosses());
        }

        @Test
        @DisplayName("should return stats for player with losses")
        void shouldReturnStatsForPlayerWithLosses() {
            // Given
            ProfileId opponent = aProfileId();
            createCompletedLobby(profileId, opponent, gameId, opponent);

            // When
            PlayerStatsDto stats = statisticsService.getStatsForProfile(profileId);

            // Then
            assertEquals(0, stats.totalWins());
            assertEquals(1, stats.totalLosses());
        }

        @Test
        @DisplayName("should return stats for player with draws")
        void shouldReturnStatsForPlayerWithDraws() {
            // Given
            createCompletedLobby(profileId, aProfileId(), gameId, null);

            // When
            PlayerStatsDto stats = statisticsService.getStatsForProfile(profileId);

            // Then
            assertEquals(0, stats.totalWins());
            assertEquals(0, stats.totalLosses());
            assertEquals(1, stats.totalDraws());
        }

        @Test
        @DisplayName("should count achievements")
        void shouldCountAchievements() {
            // Given
            Achievement achievement = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .build();
            when(achievementService.getAchievementsForProfile(profileId))
                    .thenReturn(List.of(achievement));

            // When
            PlayerStatsDto stats = statisticsService.getStatsForProfile(profileId);

            // Then
            assertEquals(1, stats.totalAchievements());
        }

        @Test
        @DisplayName("should count games with activity")
        void shouldCountGamesWithActivity() {
            // Given
            Game game2 = aGame().withName("Go").build();
            gameRepository.save(game2);
            
            createCompletedLobby(profileId, aProfileId(), gameId, profileId);
            createCompletedLobby(profileId, aProfileId(), game2.getGameId(), profileId);

            // When
            PlayerStatsDto stats = statisticsService.getStatsForProfile(profileId);

            // Then
            assertEquals(2, stats.gamesWithActivity());
        }
    }

    @Nested
    @DisplayName("When getting game stats for profile")
    class GettingGameStatsForProfile {

        @Test
        @DisplayName("should return game stats with wins, losses, and draws")
        void shouldReturnGameStatsWithWinsLossesAndDraws() {
            // Given
            ProfileId opponent = aProfileId();
            createCompletedLobby(profileId, opponent, gameId, profileId);
            createCompletedLobby(profileId, opponent, gameId, opponent);
            createCompletedLobby(profileId, opponent, gameId, null);

            when(gameCatalogService.getGameById(gameId)).thenReturn(testGame);

            // When
            GameStatsDto gameStats = statisticsService.getGameStatsForProfile(profileId, gameId);

            // Then
            assertAll("game stats",
                    () -> assertEquals(gameId.id(), gameStats.gameId()),
                    () -> assertEquals("Chess", gameStats.gameName()),
                    () -> assertEquals(1, gameStats.wins()),
                    () -> assertEquals(1, gameStats.losses()),
                    () -> assertEquals(1, gameStats.draws()),
                    () -> assertEquals(3, gameStats.totalGamesPlayed())
            );
        }

        @Test
        @DisplayName("should return achievement progress")
        void shouldReturnAchievementProgress() {
            // Given
            Achievement achievement = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .withAchievementCode("FIRST_WIN")
                    .build();
            when(achievementService.getAchievementsForProfileAndGame(profileId, gameId))
                    .thenReturn(List.of(achievement));
            when(gameCatalogService.getGameById(gameId)).thenReturn(testGame);

            // When
            GameStatsDto gameStats = statisticsService.getGameStatsForProfile(profileId, gameId);

            // Then
            assertEquals(1, gameStats.achievementsUnlocked());
            assertEquals(2, gameStats.totalAchievements());
        }

        @Test
        @DisplayName("should return null when game not found")
        void shouldReturnNullWhenGameNotFound() {
            // Given
            GameId unknownGameId = aGameId();
            when(gameCatalogService.getGameById(unknownGameId))
                    .thenThrow(new RuntimeException("Game not found"));

            // When
            GameStatsDto gameStats = statisticsService.getGameStatsForProfile(profileId, unknownGameId);

            // Then
            assertNull(gameStats);
        }
    }

    @Nested
    @DisplayName("When getting achievements by game")
    class GettingAchievementsByGame {

        @Test
        @DisplayName("should return empty list when no achievements")
        void shouldReturnEmptyListWhenNoAchievements() {
            // When
            List<GameAchievementsDto> achievements = statisticsService.getAchievementsByGame(profileId);

            // Then
            assertTrue(achievements.isEmpty());
        }

        @Test
        @DisplayName("should group achievements by game")
        void shouldGroupAchievementsByGame() {
            // Given
            Achievement achievement1 = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .withAchievementCode("FIRST_WIN")
                    .build();
            
            when(achievementService.getAchievementsForProfile(profileId))
                    .thenReturn(List.of(achievement1));
            when(gameCatalogService.getGameById(gameId)).thenReturn(testGame);

            createCompletedLobby(profileId, aProfileId(), gameId, profileId);

            // When
            List<GameAchievementsDto> achievements = statisticsService.getAchievementsByGame(profileId);

            // Then
            assertEquals(1, achievements.size());
            assertEquals("Chess", achievements.get(0).gameName());
        }

        @Test
        @DisplayName("should show locked and unlocked achievements")
        void shouldShowLockedAndUnlockedAchievements() {
            // Given
            Achievement unlockedAchievement = anAchievement()
                    .withProfileId(profileId)
                    .withGameId(gameId)
                    .withAchievementCode("FIRST_WIN")
                    .build();

            when(achievementService.getAchievementsForProfile(profileId))
                    .thenReturn(List.of(unlockedAchievement));
            when(gameCatalogService.getGameById(gameId)).thenReturn(testGame);

            createCompletedLobby(profileId, aProfileId(), gameId, profileId);

            // When
            List<GameAchievementsDto> achievements = statisticsService.getAchievementsByGame(profileId);

            // Then
            assertEquals(1, achievements.size());
            GameAchievementsDto gameAchievements = achievements.get(0);
            assertEquals(2, gameAchievements.totalCount());
            assertEquals(1, gameAchievements.unlockedCount());

            long unlockedCount = gameAchievements.achievements().stream()
                    .filter(AchievementDetailDto::unlocked)
                    .count();
            long lockedCount = gameAchievements.achievements().stream()
                    .filter(a -> !a.unlocked())
                    .count();
            assertEquals(1, unlockedCount);
            assertEquals(1, lockedCount);
        }
    }

    private void createCompletedLobby(ProfileId player1, ProfileId player2, GameId gameId, ProfileId winnerId) {
        Lobby lobby = aLobby()
                .withHostUserId(player1)
                .withGameId(gameId)
                .withMinPlayers(2)
                .withMaxPlayers(2)
                .build();
        lobby.addParticipant(player2);
        lobby.start();
        
        if (winnerId != null) {
            ProfileId loserId = winnerId.equals(player1) ? player2 : player1;
            lobby.complete(winnerId, loserId);
        } else {
            lobby.complete();
        }
        
        lobbyRepository.save(lobby);
    }
}
