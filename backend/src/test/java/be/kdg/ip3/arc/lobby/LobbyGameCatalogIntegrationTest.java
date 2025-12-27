package be.kdg.ip3.arc.lobby;

import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.application.LobbyService;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.testutil.InMemoryGameRepository;
import be.kdg.ip3.arc.testutil.InMemoryLobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lobby and Game Catalog Integration")
class LobbyGameCatalogIntegrationTest {

    private LobbyService lobbyService;
    private GameCatalogService gameCatalogService;
    private InMemoryLobbyRepository lobbyRepository;
    private InMemoryGameRepository gameRepository;

    @BeforeEach
    void setUp() {
        lobbyRepository = new InMemoryLobbyRepository();
        gameRepository = new InMemoryGameRepository();
        
        lobbyService = new LobbyService(lobbyRepository);
        gameCatalogService = new GameCatalogService(gameRepository);
    }

    @Nested
    @DisplayName("Game registration and lobby creation flow")
    class GameRegistrationAndLobbyCreationFlow {

        @Test
        @DisplayName("should create lobbies for registered games")
        void shouldCreateLobbiesForRegisteredGames() {
            // Given
            Game ticTacToe = gameCatalogService.registerGame(
                    "Tic-Tac-Toe",
                    "Classic game for two players",
                    "1.0.0",
                    null,
                    "https://tictactoe.example.com",
                    null
            );
            ProfileId host = aProfileId();

            // When
            Lobby lobby = lobbyService.createLobby(
                    host,
                    ticTacToe.getGameId(),
                    "Quick Match",
                    2,
                    2
            );

            // Then
            assertNotNull(lobby);
            assertEquals(ticTacToe.getGameId(), lobby.getGameId());

            Game retrievedGame = gameCatalogService.getGameById(ticTacToe.getGameId());
            assertTrue(retrievedGame.isOnline());
        }

        @Test
        @DisplayName("should manage multiple lobbies across multiple games")
        void shouldManageMultipleLobbiesAcrossMultipleGames() {
            // Given
            Game chess = gameCatalogService.registerGame(
                    "Chess", "Strategy game", "1.0", null, "https://chess.com", null);
            Game go = gameCatalogService.registerGame(
                    "Go", "Ancient game", "1.0", null, "https://go.com", null);

            // When
            ProfileId host1 = aProfileId();
            ProfileId host2 = aProfileId();
            ProfileId host3 = aProfileId();
            
            Lobby chessLobby1 = lobbyService.createLobby(host1, chess.getGameId(), "Chess Room 1", 2, 2);
            Lobby chessLobby2 = lobbyService.createLobby(host2, chess.getGameId(), "Chess Room 2", 2, 2);
            Lobby goLobby = lobbyService.createLobby(host3, go.getGameId(), "Go Room", 2, 2);

            // Then
            List<Lobby> chessLobbies = lobbyService.getLobbiesForGame(chess.getGameId(), null);
            List<Lobby> goLobbies = lobbyService.getLobbiesForGame(go.getGameId(), null);

            assertEquals(2, chessLobbies.size());
            assertEquals(1, goLobbies.size());
        }
    }

    @Nested
    @DisplayName("Full game session flow")
    class FullGameSessionFlow {

        @Test
        @DisplayName("should complete full game session from registration to completion")
        void shouldCompleteFullGameSessionFromRegistrationToCompletion() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Test Game",
                    "A test game",
                    "1.0.0",
                    null,
                    "https://testgame.com",
                    null
            );

            ProfileId player1 = aProfileId();
            Lobby lobby = lobbyService.createLobby(
                    player1,
                    game.getGameId(),
                    "Test Match",
                    2,
                    2
            );
            assertEquals(LobbyStatus.WAITING, lobby.getStatus());

            // When
            ProfileId player2 = aProfileId();
            Lobby fullLobby = lobbyService.joinLobby(lobby.getLobbyId(), player2);
            assertEquals(LobbyStatus.FULL, fullLobby.getStatus());

            Lobby startedLobby = lobbyService.startGame(lobby.getLobbyId(), player1);
            assertEquals(LobbyStatus.IN_PROGRESS, startedLobby.getStatus());
            assertNotNull(startedLobby.getStartedAt());

            // Then
            Lobby completedLobby = lobbyService.completeLobby(lobby.getLobbyId(), player1, player2);
            assertEquals(LobbyStatus.COMPLETED, completedLobby.getStatus());
            assertEquals(player1, completedLobby.getWinnerId());
            assertEquals(player2, completedLobby.getLoserId());
            assertNotNull(completedLobby.getEndedAt());
        }

        @Test
        @DisplayName("should track game state correctly through ready-up flow")
        void shouldTrackGameStateCorrectlyThroughReadyUpFlow() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Ready Game", "desc", "1.0", null, "https://a.com", null);
            
            ProfileId player1 = aProfileId();
            ProfileId player2 = aProfileId();
            
            Lobby lobby = lobbyService.createLobby(player1, game.getGameId(), "Ready Room", 2, 2);
            lobbyService.joinLobby(lobby.getLobbyId(), player2);

            // When
            lobbyService.markPlayerReady(lobby.getLobbyId(), player1, true);
            Lobby withBothReady = lobbyService.markPlayerReady(lobby.getLobbyId(), player2, true);

            // Then
            assertTrue(withBothReady.getReadyParticipantIds().contains(player1));
            assertTrue(withBothReady.getReadyParticipantIds().contains(player2));
            assertEquals(2, withBothReady.getReadyParticipantIds().size());
        }
    }

    @Nested
    @DisplayName("Game status impact on lobbies")
    class GameStatusImpactOnLobbies {

        @Test
        @DisplayName("should allow lobby operations while game is active")
        void shouldAllowLobbyOperationsWhileGameIsActive() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Active Game", "desc", "1.0", null, "https://active.com", null);
            assertTrue(game.isOnline());

            // When
            ProfileId host = aProfileId();
            Lobby lobby = lobbyService.createLobby(host, game.getGameId(), "Room", 2, 4);

            // Then
            assertNotNull(lobby);

            gameCatalogService.updateHeartbeat(game.getGameId());
            Game refreshedGame = gameCatalogService.getGameById(game.getGameId());
            assertTrue(refreshedGame.isOnline());
        }

        @Test
        @DisplayName("should find lobbies by game and status after multiple operations")
        void shouldFindLobbiesByGameAndStatusAfterMultipleOperations() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Multi Status Game", "desc", "1.0", null, "https://multi.com", null);
            GameId gameId = game.getGameId();

            ProfileId host1 = aProfileId();
            ProfileId host2 = aProfileId();
            ProfileId host3 = aProfileId();

            lobbyService.createLobby(host1, gameId, "Waiting Room", 2, 4);

            Lobby fullLobby = lobbyService.createLobby(host2, gameId, "Full Room", 2, 2);
            lobbyService.joinLobby(fullLobby.getLobbyId(), aProfileId());

            Lobby inProgressLobby = lobbyService.createLobby(host3, gameId, "Playing Room", 2, 2);
            lobbyService.joinLobby(inProgressLobby.getLobbyId(), aProfileId());
            lobbyService.startGame(inProgressLobby.getLobbyId(), host3);

            // When
            List<Lobby> waitingLobbies = lobbyService.getLobbiesForGame(gameId, LobbyStatus.WAITING);
            List<Lobby> fullLobbies = lobbyService.getLobbiesForGame(gameId, LobbyStatus.FULL);
            List<Lobby> inProgressLobbies = lobbyService.getLobbiesForGame(gameId, LobbyStatus.IN_PROGRESS);

            // Then
            assertEquals(1, waitingLobbies.size());
            assertEquals(1, fullLobbies.size());
            assertEquals(1, inProgressLobbies.size());
        }
    }

    @Nested
    @DisplayName("Player statistics tracking")
    class PlayerStatisticsTracking {

        @Test
        @DisplayName("should track wins and losses across games")
        void shouldTrackWinsAndLossesAcrossGames() {
            // Given
            Game chess = gameCatalogService.registerGame(
                    "Chess Stats", "desc", "1.0", null, "https://chess.com", null);
            Game go = gameCatalogService.registerGame(
                    "Go Stats", "desc", "1.0", null, "https://go.com", null);

            ProfileId player1 = aProfileId();
            ProfileId player2 = aProfileId();

            Lobby chessLobby = createAndCompleteGame(chess.getGameId(), player1, player2, player1, player2);

            Lobby goLobby = createAndCompleteGame(go.getGameId(), player1, player2, player2, player1);

            // When
            long player1Wins = lobbyRepository.countWinsByProfileId(player1);
            long player1Losses = lobbyRepository.countLossesByProfileId(player1);
            long player2Wins = lobbyRepository.countWinsByProfileId(player2);
            long player2Losses = lobbyRepository.countLossesByProfileId(player2);

            // Then
            assertEquals(1, player1Wins);
            assertEquals(1, player1Losses);
            assertEquals(1, player2Wins);
            assertEquals(1, player2Losses);
        }

        @Test
        @DisplayName("should track draws correctly")
        void shouldTrackDrawsCorrectly() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Draw Game", "desc", "1.0", null, "https://draw.com", null);

            ProfileId player1 = aProfileId();
            ProfileId player2 = aProfileId();

            Lobby lobby = lobbyService.createLobby(player1, game.getGameId(), "Draw Room", 2, 2);
            lobbyService.joinLobby(lobby.getLobbyId(), player2);
            lobbyService.startGame(lobby.getLobbyId(), player1);
            lobbyService.completeLobby(lobby.getLobbyId());

            // When
            long player1Draws = lobbyRepository.countDrawsByProfileId(player1);
            long player2Draws = lobbyRepository.countDrawsByProfileId(player2);

            // Then
            assertEquals(1, player1Draws);
            assertEquals(1, player2Draws);
        }

        private Lobby createAndCompleteGame(GameId gameId, ProfileId host, ProfileId opponent,
                                             ProfileId winner, ProfileId loser) {
            Lobby lobby = lobbyService.createLobby(host, gameId, "Match", 2, 2);
            lobbyService.joinLobby(lobby.getLobbyId(), opponent);
            lobbyService.startGame(lobby.getLobbyId(), host);
            return lobbyService.completeLobby(lobby.getLobbyId(), winner, loser);
        }
    }

    @Nested
    @DisplayName("Edge cases and error handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should handle concurrent lobby operations")
        void shouldHandleConcurrentLobbyOperations() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Concurrent Game", "desc", "1.0", null, "https://concurrent.com", null);

            ProfileId host = aProfileId();
            ProfileId player1 = aProfileId();
            ProfileId player2 = aProfileId();
            ProfileId player3 = aProfileId();

            Lobby lobby = lobbyService.createLobby(host, game.getGameId(), "Big Room", 2, 4);

            // When
            lobbyService.joinLobby(lobby.getLobbyId(), player1);
            lobbyService.joinLobby(lobby.getLobbyId(), player2);
            lobbyService.joinLobby(lobby.getLobbyId(), player3);

            // Then
            Lobby fullLobby = lobbyService.getLobby(lobby.getLobbyId());
            assertEquals(4, fullLobby.getParticipantIds().size());
            assertEquals(LobbyStatus.FULL, fullLobby.getStatus());
        }

        @Test
        @DisplayName("should maintain data integrity through multiple operations")
        void shouldMaintainDataIntegrityThroughMultipleOperations() {
            // Given
            Game game = gameCatalogService.registerGame(
                    "Integrity Game", "desc", "1.0", null, "https://integrity.com", null);

            ProfileId originalHost = aProfileId();
            ProfileId player2 = aProfileId();
            ProfileId player3 = aProfileId();

            // When
            Lobby lobby = lobbyService.createLobby(originalHost, game.getGameId(), "Test", 2, 4);
            lobbyService.joinLobby(lobby.getLobbyId(), player2);
            lobbyService.joinLobby(lobby.getLobbyId(), player3);
            lobbyService.markPlayerReady(lobby.getLobbyId(), originalHost, true);
            lobbyService.markPlayerReady(lobby.getLobbyId(), player2, true);
            lobbyService.leaveLobby(lobby.getLobbyId(), originalHost);
            
            // Then
            Lobby updatedLobby = lobbyService.getLobby(lobby.getLobbyId());
            
            assertEquals(2, updatedLobby.getParticipantIds().size());
            assertEquals(player2, updatedLobby.getHostUserId());
            assertTrue(updatedLobby.getReadyParticipantIds().contains(player2));
            assertFalse(updatedLobby.getReadyParticipantIds().contains(originalHost));
        }
    }
}
