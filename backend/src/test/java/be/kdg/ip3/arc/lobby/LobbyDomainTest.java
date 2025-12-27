package be.kdg.ip3.arc.lobby;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lobby Domain")
class LobbyDomainTest {

    private GameId gameId;
    private ProfileId hostId;

    @BeforeEach
    void setUp() {
        gameId = aGameId();
        hostId = aProfileId();
    }

    @Nested
    @DisplayName("When creating a new lobby")
    class LobbyCreation {

        @Test
        @DisplayName("should create a lobby with valid parameters")
        void shouldCreateLobbyWithValidParameters() {
            // When
            Lobby lobby = aLobby()
                    .withGameId(gameId)
                    .withHostUserId(hostId)
                    .withName("My Game Room")
                    .withMinPlayers(2)
                    .withMaxPlayers(4)
                    .build();

            // Then
            assertAll("lobby creation",
                    () -> assertNotNull(lobby.getLobbyId()),
                    () -> assertEquals(gameId, lobby.getGameId()),
                    () -> assertEquals(hostId, lobby.getHostUserId()),
                    () -> assertEquals("My Game Room", lobby.getName()),
                    () -> assertEquals(2, lobby.getMinPlayers()),
                    () -> assertEquals(4, lobby.getMaxPlayers()),
                    () -> assertEquals(LobbyStatus.WAITING, lobby.getStatus()),
                    () -> assertTrue(lobby.getParticipantIds().contains(hostId)),
                    () -> assertEquals(1, lobby.getParticipantIds().size())
            );
        }

        @Test
        @DisplayName("should include host as first participant")
        void shouldIncludeHostAsFirstParticipant() {
            // When
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();

            // Then
            assertTrue(lobby.getParticipantIds().contains(hostId));
            assertEquals(hostId, lobby.getParticipantIds().getFirst());
        }

        @Test
        @DisplayName("should reject null game ID")
        void shouldRejectNullGameId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Lobby(null, hostId, "Test", 2, 4));
        }

        @Test
        @DisplayName("should reject blank game ID")
        void shouldRejectBlankGameId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Lobby(GameId.of("   "), hostId, "Test", 2, 4));
        }

        @Test
        @DisplayName("should reject null host ID")
        void shouldRejectNullHostId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Lobby(gameId, null, "Test", 2, 4));
        }

        @Test
        @DisplayName("should reject blank lobby name")
        void shouldRejectBlankLobbyName() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Lobby(gameId, hostId, "   ", 2, 4));
        }

        @Test
        @DisplayName("should reject min players less than 1")
        void shouldRejectMinPlayersLessThanOne() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Lobby(gameId, hostId, "Test", 0, 4));
        }

        @Test
        @DisplayName("should reject max players less than min players")
        void shouldRejectMaxPlayersLessThanMinPlayers() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new Lobby(gameId, hostId, "Test", 4, 2));
        }
    }

    @Nested
    @DisplayName("When managing participants")
    class ParticipantManagement {

        @Test
        @DisplayName("should allow a user to join a waiting lobby")
        void shouldAllowUserToJoinWaitingLobby() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(4)
                    .build();
            ProfileId newPlayer = aProfileId();

            // When
            lobby.addParticipant(newPlayer);

            // Then
            assertEquals(2, lobby.getParticipantIds().size());
            assertTrue(lobby.getParticipantIds().contains(newPlayer));
        }

        @Test
        @DisplayName("should change status to FULL when max players reached")
        void shouldChangeStatusToFullWhenMaxPlayersReached() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(2)
                    .build();
            ProfileId secondPlayer = aProfileId();

            // When
            lobby.addParticipant(secondPlayer);

            // Then
            assertEquals(LobbyStatus.FULL, lobby.getStatus());
        }

        @Test
        @DisplayName("should reject duplicate participant")
        void shouldRejectDuplicateParticipant() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.addParticipant(hostId));
        }

        @Test
        @DisplayName("should reject participant when lobby is full")
        void shouldRejectParticipantWhenLobbyIsFull() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMaxPlayers(2)
                    .build();
            lobby.addParticipant(aProfileId());
            ProfileId thirdPlayer = aProfileId();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.addParticipant(thirdPlayer));
        }

        @Test
        @DisplayName("should allow participant to leave a waiting lobby")
        void shouldAllowParticipantToLeaveWaitingLobby() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMaxPlayers(4)
                    .build();
            ProfileId secondPlayer = aProfileId();
            lobby.addParticipant(secondPlayer);

            // When
            lobby.removeParticipant(secondPlayer);

            // Then
            assertEquals(1, lobby.getParticipantIds().size());
            assertFalse(lobby.getParticipantIds().contains(secondPlayer));
        }

        @Test
        @DisplayName("should transfer host when host leaves")
        void shouldTransferHostWhenHostLeaves() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMaxPlayers(4)
                    .build();
            ProfileId secondPlayer = aProfileId();
            lobby.addParticipant(secondPlayer);

            // When
            lobby.removeParticipant(hostId);

            // Then
            assertEquals(secondPlayer, lobby.getHostUserId());
            assertEquals(1, lobby.getParticipantIds().size());
        }

        @Test
        @DisplayName("should signal deletion when last participant leaves")
        void shouldSignalDeletionWhenLastParticipantLeaves() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();

            // When
            boolean shouldDelete = lobby.removeParticipant(hostId);

            // Then
            assertTrue(shouldDelete);
        }

        @Test
        @DisplayName("should change status from FULL to WAITING when participant leaves")
        void shouldChangeStatusFromFullToWaitingWhenParticipantLeaves() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(2)
                    .build();
            ProfileId secondPlayer = aProfileId();
            lobby.addParticipant(secondPlayer);
            assertEquals(LobbyStatus.FULL, lobby.getStatus());

            // When
            lobby.removeParticipant(secondPlayer);

            // Then
            assertEquals(LobbyStatus.WAITING, lobby.getStatus());
        }
    }

    @Nested
    @DisplayName("When managing game lifecycle")
    class GameLifecycle {

        @Test
        @DisplayName("should allow host to start game with enough players")
        void shouldAllowHostToStartGameWithEnoughPlayers() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(4)
                    .build();
            lobby.addParticipant(aProfileId());

            // When
            lobby.startByHost(hostId);

            // Then
            assertEquals(LobbyStatus.IN_PROGRESS, lobby.getStatus());
            assertNotNull(lobby.getStartedAt());
        }

        @Test
        @DisplayName("should reject start by non-host")
        void shouldRejectStartByNonHost() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(4)
                    .build();
            ProfileId otherPlayer = aProfileId();
            lobby.addParticipant(otherPlayer);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.startByHost(otherPlayer));
        }

        @Test
        @DisplayName("should reject start with insufficient players")
        void shouldRejectStartWithInsufficientPlayers() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(4)
                    .build();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.startByHost(hostId));
        }

        @Test
        @DisplayName("should complete an in-progress game")
        void shouldCompleteInProgressGame() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(2)
                    .build();
            ProfileId secondPlayer = aProfileId();
            lobby.addParticipant(secondPlayer);
            lobby.startByHost(hostId);

            // When
            lobby.complete();

            // Then
            assertEquals(LobbyStatus.COMPLETED, lobby.getStatus());
            assertNotNull(lobby.getEndedAt());
        }

        @Test
        @DisplayName("should complete game with winner and loser")
        void shouldCompleteGameWithWinnerAndLoser() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(2)
                    .build();
            ProfileId secondPlayer = aProfileId();
            lobby.addParticipant(secondPlayer);
            lobby.startByHost(hostId);

            // When
            lobby.complete(hostId, secondPlayer);

            // Then
            assertEquals(LobbyStatus.COMPLETED, lobby.getStatus());
            assertEquals(hostId, lobby.getWinnerId());
            assertEquals(secondPlayer, lobby.getLoserId());
        }

        @Test
        @DisplayName("should allow AI as winner")
        void shouldAllowAiAsWinner() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(1)
                    .withMaxPlayers(2)
                    .build();
            lobby.start();
            ProfileId aiPlayer = anAiProfileId();

            // When
            lobby.complete(aiPlayer, hostId);

            // Then
            assertEquals(aiPlayer, lobby.getWinnerId());
            assertEquals(hostId, lobby.getLoserId());
        }

        @Test
        @DisplayName("should reject completing a waiting lobby")
        void shouldRejectCompletingWaitingLobby() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();

            // Then
            assertThrows(IllegalStateException.class, lobby::complete);
        }

        @Test
        @DisplayName("should reject winner and loser being the same player")
        void shouldRejectWinnerAndLoserBeingSamePlayer() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(2)
                    .build();
            lobby.addParticipant(aProfileId());
            lobby.startByHost(hostId);

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    lobby.complete(hostId, hostId));
        }
    }

    @Nested
    @DisplayName("When managing ready status")
    class ReadyStatusManagement {

        @Test
        @DisplayName("should mark player as ready")
        void shouldMarkPlayerAsReady() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();

            // When
            lobby.markPlayerReady(hostId, true);

            // Then
            assertTrue(lobby.getReadyParticipantIds().contains(hostId));
        }

        @Test
        @DisplayName("should unmark player as ready")
        void shouldUnmarkPlayerAsReady() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();
            lobby.markPlayerReady(hostId, true);

            // When
            lobby.markPlayerReady(hostId, false);

            // Then
            assertFalse(lobby.getReadyParticipantIds().contains(hostId));
        }

        @Test
        @DisplayName("should reject ready status from non-participant")
        void shouldRejectReadyStatusFromNonParticipant() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();
            ProfileId nonParticipant = aProfileId();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.markPlayerReady(nonParticipant, true));
        }
    }

    @Nested
    @DisplayName("When validating deletion")
    class DeletionValidation {

        @Test
        @DisplayName("should allow host to delete waiting lobby")
        void shouldAllowHostToDeleteWaitingLobby() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();

            // Then
            assertDoesNotThrow(() -> lobby.validateCanBeDeleted(hostId));
        }

        @Test
        @DisplayName("should reject non-host from deleting lobby")
        void shouldRejectNonHostFromDeletingLobby() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .build();
            ProfileId otherPlayer = aProfileId();
            lobby.addParticipant(otherPlayer);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.validateCanBeDeleted(otherPlayer));
        }

        @Test
        @DisplayName("should reject deleting in-progress lobby")
        void shouldRejectDeletingInProgressLobby() {
            // Given
            Lobby lobby = aLobby()
                    .withHostUserId(hostId)
                    .withMinPlayers(2)
                    .withMaxPlayers(2)
                    .build();
            lobby.addParticipant(aProfileId());
            lobby.startByHost(hostId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    lobby.validateCanBeDeleted(hostId));
        }
    }
}
