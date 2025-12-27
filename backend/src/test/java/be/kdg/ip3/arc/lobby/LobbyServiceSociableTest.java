package be.kdg.ip3.arc.lobby;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.application.LobbyService;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.testutil.InMemoryLobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lobby Service")
class LobbyServiceSociableTest {

    private LobbyService lobbyService;
    private InMemoryLobbyRepository lobbyRepository;

    private GameId gameId;
    private ProfileId hostId;

    @BeforeEach
    void setUp() {
        lobbyRepository = new InMemoryLobbyRepository();
        lobbyService = new LobbyService(lobbyRepository);

        gameId = aGameId();
        hostId = aProfileId();
    }

    @Nested
    @DisplayName("When creating lobbies")
    class LobbyCreation {

        @Test
        @DisplayName("should create and persist a new lobby")
        void shouldCreateAndPersistNewLobby() {
            // When
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Lobby", 2, 4);

            // Then
            assertNotNull(lobby);
            assertNotNull(lobby.getLobbyId());
            assertEquals(1, lobbyRepository.count());

            Lobby retrieved = lobbyService.getLobby(lobby.getLobbyId());
            assertEquals(lobby.getLobbyId(), retrieved.getLobbyId());
            assertEquals(hostId, retrieved.getHostUserId());
            assertEquals(gameId, retrieved.getGameId());
        }

        @Test
        @DisplayName("should create lobby with correct initial state")
        void shouldCreateLobbyWithCorrectInitialState() {
            // When
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "My Room", 2, 6);

            // Then
            assertAll("initial lobby state",
                    () -> assertEquals(LobbyStatus.WAITING, lobby.getStatus()),
                    () -> assertEquals(2, lobby.getMinPlayers()),
                    () -> assertEquals(6, lobby.getMaxPlayers()),
                    () -> assertEquals("My Room", lobby.getName()),
                    () -> assertTrue(lobby.getParticipantIds().contains(hostId)),
                    () -> assertEquals(1, lobby.getParticipantIds().size())
            );
        }

        @Test
        @DisplayName("should allow creating multiple lobbies for same game")
        void shouldAllowCreatingMultipleLobbiesForSameGame() {
            // When
            Lobby lobby1 = lobbyService.createLobby(hostId, gameId, "Room 1", 2, 4);
            Lobby lobby2 = lobbyService.createLobby(aProfileId(), gameId, "Room 2", 2, 4);

            // Then
            assertEquals(2, lobbyRepository.count());
            assertNotEquals(lobby1.getLobbyId(), lobby2.getLobbyId());
        }
    }

    @Nested
    @DisplayName("When joining lobbies")
    class JoiningLobbies {

        @Test
        @DisplayName("should allow user to join existing lobby")
        void shouldAllowUserToJoinExistingLobby() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Open Room", 2, 4);
            ProfileId joiningPlayer = aProfileId();

            // When
            Lobby updatedLobby = lobbyService.joinLobby(lobby.getLobbyId(), joiningPlayer);

            // Then
            assertEquals(2, updatedLobby.getParticipantIds().size());
            assertTrue(updatedLobby.getParticipantIds().contains(joiningPlayer));
        }

        @Test
        @DisplayName("should persist joined state")
        void shouldPersistJoinedState() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Open Room", 2, 4);
            ProfileId joiningPlayer = aProfileId();

            // When
            lobbyService.joinLobby(lobby.getLobbyId(), joiningPlayer);

            // Then
            Lobby retrieved = lobbyService.getLobby(lobby.getLobbyId());
            assertTrue(retrieved.getParticipantIds().contains(joiningPlayer));
        }

        @Test
        @DisplayName("should update status to FULL when lobby fills up")
        void shouldUpdateStatusToFullWhenLobbyFillsUp() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "2-Player Room", 2, 2);

            // When
            Lobby fullLobby = lobbyService.joinLobby(lobby.getLobbyId(), aProfileId());

            // Then
            assertEquals(LobbyStatus.FULL, fullLobby.getStatus());
        }

        @Test
        @DisplayName("should throw exception when joining non-existent lobby")
        void shouldThrowExceptionWhenJoiningNonExistentLobby() {
            // Given
            var nonExistentId = be.kdg.ip3.arc.lobby.shared.LobbyId.generate();

            // Then
            assertThrows(LobbyNotFoundException.class, () ->
                    lobbyService.joinLobby(nonExistentId, aProfileId()));
        }
    }

    @Nested
    @DisplayName("When leaving lobbies")
    class LeavingLobbies {

        @Test
        @DisplayName("should allow participant to leave lobby")
        void shouldAllowParticipantToLeaveLobby() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 4);
            ProfileId secondPlayer = aProfileId();
            lobbyService.joinLobby(lobby.getLobbyId(), secondPlayer);

            // When
            Lobby updatedLobby = lobbyService.leaveLobby(lobby.getLobbyId(), secondPlayer);

            // Then
            assertNotNull(updatedLobby);
            assertEquals(1, updatedLobby.getParticipantIds().size());
            assertFalse(updatedLobby.getParticipantIds().contains(secondPlayer));
        }

        @Test
        @DisplayName("should delete lobby when last participant leaves")
        void shouldDeleteLobbyWhenLastParticipantLeaves() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Solo Room", 1, 4);

            // When
            Lobby result = lobbyService.leaveLobby(lobby.getLobbyId(), hostId);

            // Then
            assertNull(result);
            assertEquals(0, lobbyRepository.count());
        }

        @Test
        @DisplayName("should transfer host when host leaves with other participants")
        void shouldTransferHostWhenHostLeavesWithOtherParticipants() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 4);
            ProfileId secondPlayer = aProfileId();
            lobbyService.joinLobby(lobby.getLobbyId(), secondPlayer);

            // When
            Lobby updatedLobby = lobbyService.leaveLobby(lobby.getLobbyId(), hostId);

            // Then
            assertEquals(secondPlayer, updatedLobby.getHostUserId());
        }
    }

    @Nested
    @DisplayName("When starting games")
    class StartingGames {

        @Test
        @DisplayName("should start game when host initiates and enough players present")
        void shouldStartGameWhenHostInitiatesAndEnoughPlayersPresent() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Ready Room", 2, 4);
            lobbyService.joinLobby(lobby.getLobbyId(), aProfileId());

            // When
            Lobby startedLobby = lobbyService.startGame(lobby.getLobbyId(), hostId);

            // Then
            assertEquals(LobbyStatus.IN_PROGRESS, startedLobby.getStatus());
            assertNotNull(startedLobby.getStartedAt());
        }

        @Test
        @DisplayName("should persist started state")
        void shouldPersistStartedState() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Ready Room", 2, 4);
            lobbyService.joinLobby(lobby.getLobbyId(), aProfileId());

            // When
            lobbyService.startGame(lobby.getLobbyId(), hostId);

            // Then
            Lobby retrieved = lobbyService.getLobby(lobby.getLobbyId());
            assertEquals(LobbyStatus.IN_PROGRESS, retrieved.getStatus());
        }
    }

    @Nested
    @DisplayName("When completing games")
    class CompletingGames {

        @Test
        @DisplayName("should complete game without winner/loser")
        void shouldCompleteGameWithoutWinnerLoser() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 2);
            lobbyService.joinLobby(lobby.getLobbyId(), aProfileId());
            lobbyService.startGame(lobby.getLobbyId(), hostId);

            // When
            Lobby completedLobby = lobbyService.completeLobby(lobby.getLobbyId());

            // Then
            assertEquals(LobbyStatus.COMPLETED, completedLobby.getStatus());
            assertNotNull(completedLobby.getEndedAt());
        }

        @Test
        @DisplayName("should complete game with winner and loser")
        void shouldCompleteGameWithWinnerAndLoser() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 2);
            ProfileId secondPlayer = aProfileId();
            lobbyService.joinLobby(lobby.getLobbyId(), secondPlayer);
            lobbyService.startGame(lobby.getLobbyId(), hostId);

            // When
            Lobby completedLobby = lobbyService.completeLobby(lobby.getLobbyId(), hostId, secondPlayer);

            // Then
            assertEquals(LobbyStatus.COMPLETED, completedLobby.getStatus());
            assertEquals(hostId, completedLobby.getWinnerId());
            assertEquals(secondPlayer, completedLobby.getLoserId());
        }
    }

    @Nested
    @DisplayName("When querying lobbies")
    class QueryingLobbies {

        @Test
        @DisplayName("should find lobbies by game")
        void shouldFindLobbiesByGame() {
            // Given
            GameId game1 = aGameId();
            GameId game2 = aGameId();
            lobbyService.createLobby(aProfileId(), game1, "Room 1", 2, 4);
            lobbyService.createLobby(aProfileId(), game1, "Room 2", 2, 4);
            lobbyService.createLobby(aProfileId(), game2, "Room 3", 2, 4);

            // When
            List<Lobby> lobbiesForGame1 = lobbyService.getLobbiesForGame(game1, null);

            // Then
            assertEquals(2, lobbiesForGame1.size());
            assertTrue(lobbiesForGame1.stream().allMatch(l -> l.getGameId().equals(game1)));
        }

        @Test
        @DisplayName("should find lobbies by game and status")
        void shouldFindLobbiesByGameAndStatus() {
            // Given
            lobbyService.createLobby(hostId, gameId, "Waiting Room", 2, 4);
            Lobby fullRoom = lobbyService.createLobby(aProfileId(), gameId, "Full Room", 2, 2);
            lobbyService.joinLobby(fullRoom.getLobbyId(), aProfileId());

            // When
            List<Lobby> waitingLobbies = lobbyService.getLobbiesForGame(gameId, LobbyStatus.WAITING);
            List<Lobby> fullLobbies = lobbyService.getLobbiesForGame(gameId, LobbyStatus.FULL);

            // Then
            assertEquals(1, waitingLobbies.size());
            assertEquals(1, fullLobbies.size());
            assertEquals(LobbyStatus.FULL, fullLobbies.getFirst().getStatus());
        }

        @Test
        @DisplayName("should return null for non-existent lobby by ID")
        void shouldReturnNullForNonExistentLobbyById() {
            // When
            Lobby result = lobbyService.getLobbyById(be.kdg.ip3.arc.lobby.shared.LobbyId.generate());

            // Then
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("When managing ready status")
    class ReadyStatusManagement {

        @Test
        @DisplayName("should mark player as ready and persist")
        void shouldMarkPlayerAsReadyAndPersist() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 4);

            // When
            Lobby updatedLobby = lobbyService.markPlayerReady(lobby.getLobbyId(), hostId, true);

            // Then
            assertTrue(updatedLobby.getReadyParticipantIds().contains(hostId));

            Lobby retrieved = lobbyService.getLobby(lobby.getLobbyId());
            assertTrue(retrieved.getReadyParticipantIds().contains(hostId));
        }

        @Test
        @DisplayName("should unmark player as ready")
        void shouldUnmarkPlayerAsReady() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 4);
            lobbyService.markPlayerReady(lobby.getLobbyId(), hostId, true);

            // When
            Lobby updatedLobby = lobbyService.markPlayerReady(lobby.getLobbyId(), hostId, false);

            // Then
            assertFalse(updatedLobby.getReadyParticipantIds().contains(hostId));
        }
    }

    @Nested
    @DisplayName("When deleting lobbies")
    class DeletingLobbies {

        @Test
        @DisplayName("should delete lobby when host requests")
        void shouldDeleteLobbyWhenHostRequests() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 4);
            assertEquals(1, lobbyRepository.count());

            // When
            lobbyService.deleteLobby(lobby.getLobbyId(), hostId);

            // Then
            assertEquals(0, lobbyRepository.count());
        }

        @Test
        @DisplayName("should throw exception when non-host tries to delete")
        void shouldThrowExceptionWhenNonHostTriesToDelete() {
            // Given
            Lobby lobby = lobbyService.createLobby(hostId, gameId, "Test Room", 2, 4);
            ProfileId otherPlayer = aProfileId();
            lobbyService.joinLobby(lobby.getLobbyId(), otherPlayer);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobbyService.deleteLobby(lobby.getLobbyId(), otherPlayer));
        }
    }

    @Nested
    @DisplayName("When finding recent completed lobbies")
    class FindingRecentCompletedLobbies {

        @Test
        @DisplayName("should find completed lobby by player IDs")
        void shouldFindCompletedLobbyByPlayerIds() {
            // Given
            ProfileId player1 = aProfileId();
            ProfileId player2 = aProfileId();
            
            Lobby lobby = lobbyService.createLobby(player1, gameId, "Test Room", 2, 2);
            lobbyService.joinLobby(lobby.getLobbyId(), player2);
            lobbyService.startGame(lobby.getLobbyId(), player1);
            lobbyService.completeLobby(lobby.getLobbyId(), player1, player2);

            // When
            Lobby found = lobbyService.findRecentCompletedLobbyByPlayers(List.of(player1, player2));

            // Then
            assertNotNull(found);
            assertEquals(lobby.getLobbyId(), found.getLobbyId());
        }

        @Test
        @DisplayName("should return null when no matching lobby found")
        void shouldReturnNullWhenNoMatchingLobbyFound() {
            // When
            Lobby found = lobbyService.findRecentCompletedLobbyByPlayers(List.of(aProfileId()));

            // Then
            assertNull(found);
        }
    }
}
