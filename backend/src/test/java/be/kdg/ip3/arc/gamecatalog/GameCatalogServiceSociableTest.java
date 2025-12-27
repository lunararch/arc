package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameAlreadyExistsException;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import be.kdg.ip3.arc.testutil.InMemoryGameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Game Catalog Service")
class GameCatalogServiceSociableTest {

    private GameCatalogService gameCatalogService;
    private InMemoryGameRepository gameRepository;

    @BeforeEach
    void setUp() {
        gameRepository = new InMemoryGameRepository();
        gameCatalogService = new GameCatalogService(gameRepository);
    }

    @Nested
    @DisplayName("When registering games")
    class GameRegistration {

        @Test
        @DisplayName("should register a new game")
        void shouldRegisterNewGame() {
            // When
            Game game = gameCatalogService.registerGame(
                    "Tic-Tac-Toe",
                    "Classic game",
                    "1.0.0",
                    "https://example.com/icon.png",
                    "https://tictactoe.example.com",
                    null
            );

            // Then
            assertNotNull(game);
            assertNotNull(game.getGameId());
            assertEquals("Tic-Tac-Toe", game.getName());
            assertEquals(1, gameRepository.count());
        }

        @Test
        @DisplayName("should register game with achievements and pricing")
        void shouldRegisterGameWithAchievementsAndPricing() {
            // Given
            List<AchievementDefinition> achievements = List.of(
                    new AchievementDefinition("FIRST_WIN", "First Win", "Win first game", 50)
            );

            // When
            Game game = gameCatalogService.registerGame(
                    "Chess",
                    "Classic chess",
                    "2.0.0",
                    null,
                    "https://chess.example.com",
                    achievements,
                    new BigDecimal("14.99"),
                    "USD",
                    "Standard chess rules apply"
            );

            // Then
            assertEquals("Chess", game.getName());
            assertEquals(new BigDecimal("14.99"), game.getPrice());
            assertEquals("USD", game.getCurrency());
            assertEquals(1, game.getAchievementDefinitions().size());
        }

        @Test
        @DisplayName("should reject duplicate game name")
        void shouldRejectDuplicateGameName() {
            // Given
            gameCatalogService.registerGame("Chess", "v1", "1.0", null, "https://a.com", null);

            // Then
            assertThrows(GameAlreadyExistsException.class, () ->
                    gameCatalogService.registerGame("Chess", "v2", "1.0", null, "https://b.com", null));
        }

        @Test
        @DisplayName("should persist registered game")
        void shouldPersistRegisteredGame() {
            // When
            Game registered = gameCatalogService.registerGame(
                    "Go",
                    "Ancient strategy game",
                    "1.0.0",
                    null,
                    "https://go.example.com",
                    null
            );

            // Then
            Game retrieved = gameCatalogService.getGameById(registered.getGameId());
            assertEquals(registered.getGameId(), retrieved.getGameId());
            assertEquals("Go", retrieved.getName());
        }
    }

    @Nested
    @DisplayName("When querying games")
    class QueryingGames {

        @Test
        @DisplayName("should get game by ID")
        void shouldGetGameById() {
            // Given
            Game registered = gameCatalogService.registerGame(
                    "Checkers", "desc", "1.0", null, "https://a.com", null);

            // When
            Game retrieved = gameCatalogService.getGameById(registered.getGameId());

            // Then
            assertEquals(registered.getGameId(), retrieved.getGameId());
        }

        @Test
        @DisplayName("should throw exception for non-existent game")
        void shouldThrowExceptionForNonExistentGame() {
            // Then
            assertThrows(GameNotFoundException.class, () ->
                    gameCatalogService.getGameById(aGameId()));
        }

        @Test
        @DisplayName("should get all games with filters")
        void shouldGetAllGamesWithFilters() {
            // Given
            gameCatalogService.registerGame("Chess", "Strategy game", "1.0", null, "https://a.com", null);
            gameCatalogService.registerGame("Checkers", "Classic game", "1.0", null, "https://b.com", null);
            gameCatalogService.registerGame("Go", "Strategy game", "1.0", null, "https://c.com", null);

            // When - filter by search term
            List<Game> strategyGames = gameCatalogService.getAllGames("strategy", null, null);

            // Then
            assertEquals(2, strategyGames.size());
        }

        @Test
        @DisplayName("should sort games by name")
        void shouldSortGamesByName() {
            // Given
            gameCatalogService.registerGame("Zebra Game", "desc", "1.0", null, "https://a.com", null);
            gameCatalogService.registerGame("Alpha Game", "desc", "1.0", null, "https://b.com", null);
            gameCatalogService.registerGame("Middle Game", "desc", "1.0", null, "https://c.com", null);

            // When
            List<Game> sortedAsc = gameCatalogService.getAllGames(null, "name", "asc");
            List<Game> sortedDesc = gameCatalogService.getAllGames(null, "name", "desc");

            // Then
            assertEquals("Alpha Game", sortedAsc.get(0).getName());
            assertEquals("Zebra Game", sortedDesc.get(0).getName());
        }

        @Test
        @DisplayName("should find game ID by name ignoring case")
        void shouldFindGameIdByNameIgnoringCase() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Tic-Tac-Toe", "desc", "1.0", null, "https://a.com", null);

            // When
            Optional<String> foundId = gameCatalogService.findGameIdByNameIgnoreCase("TIC-TAC-TOE");

            // Then
            assertTrue(foundId.isPresent());
            assertEquals(game.getGameId().toString(), foundId.get());
        }
    }

    @Nested
    @DisplayName("When managing game health")
    class GameHealthManagement {

        @Test
        @DisplayName("should update heartbeat")
        void shouldUpdateHeartbeat() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "TestGame", "desc", "1.0", null, "https://a.com", null);

            // When
            gameCatalogService.updateHeartbeat(game.getGameId());

            // Then
            Game updated = gameCatalogService.getGameById(game.getGameId());
            assertNotNull(updated.getLastHeartbeat());
            assertEquals(GameStatus.ACTIVE, updated.getStatus());
        }

        @Test
        @DisplayName("should deactivate game")
        void shouldDeactivateGame() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "TestGame", "desc", "1.0", null, "https://a.com", null);
            assertEquals(GameStatus.ACTIVE, game.getStatus());

            // When
            gameCatalogService.deactivateGame(game.getGameId());

            // Then
            Game updated = gameCatalogService.getGameById(game.getGameId());
            assertEquals(GameStatus.INACTIVE, updated.getStatus());
        }

        @Test
        @DisplayName("should throw exception when updating heartbeat for non-existent game")
        void shouldThrowExceptionWhenUpdatingHeartbeatForNonExistentGame() {
            // Then
            assertThrows(GameNotFoundException.class, () ->
                    gameCatalogService.updateHeartbeat(aGameId()));
        }
    }

    @Nested
    @DisplayName("When getting active games")
    class ActiveGamesQueries {

        @Test
        @DisplayName("should return only active games")
        void shouldReturnOnlyActiveGames() {
            // Given
            Game active1 = gameCatalogService.registerGame("Active1", "desc", "1.0", null, "https://a.com", null);
            Game active2 = gameCatalogService.registerGame("Active2", "desc", "1.0", null, "https://b.com", null);
            Game inactive = gameCatalogService.registerGame("Inactive", "desc", "1.0", null, "https://c.com", null);
            gameCatalogService.deactivateGame(inactive.getGameId());

            // When
            List<Game> activeGames = gameCatalogService.getActiveGames(null, null, null);

            // Then
            assertEquals(2, activeGames.size());
            assertTrue(activeGames.stream().allMatch(Game::isOnline));
        }

        @Test
        @DisplayName("should filter active games by search term")
        void shouldFilterActiveGamesBySearchTerm() {
            // Given
            gameCatalogService.registerGame("Chess Pro", "Strategy", "1.0", null, "https://a.com", null);
            gameCatalogService.registerGame("Chess Lite", "Strategy", "1.0", null, "https://b.com", null);
            gameCatalogService.registerGame("Checkers", "Classic", "1.0", null, "https://c.com", null);

            // When
            List<Game> chessGames = gameCatalogService.getActiveGames("Chess", null, null);

            // Then
            assertEquals(2, chessGames.size());
            assertTrue(chessGames.stream().allMatch(g -> g.getName().contains("Chess")));
        }
    }
}
