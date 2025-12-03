package be.kdg.ip3.arc.lobby;

import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyId;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LobbyDomainTest {

    private static Stream<Arguments> shouldAutoStartTestCases() {
        Lobby allReadyLobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        allReadyLobby.addParticipant("user-2");
        allReadyLobby.markPlayerReady("host-user", true);
        allReadyLobby.markPlayerReady("user-2", true);

        Lobby notEnoughPlayersLobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        notEnoughPlayersLobby.markPlayerReady("host-user", true);

        Lobby inProgressLobby = createStaticInProgressLobby();

        return Stream.of(
                Arguments.of(allReadyLobby, true),
                Arguments.of(notEnoughPlayersLobby, false),
                Arguments.of(inProgressLobby, false)
        );
    }

    private static Lobby createStaticInProgressLobby() {
        return Lobby.reconstruct(
                LobbyId.of("lobby-123"),
                "game-123",
                null,
                "host-user",
                "Test Lobby",
                LobbyStatus.IN_PROGRESS,
                2, 4,
                List.of("host-user", "user-2"),
                List.of(),
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now().minusMinutes(5),
                null, null, null, null
        );
    }

    @Test
    void createLobby_withValidParameters_createsLobbySuccessfully() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThat(lobby.getLobbyId()).isNotNull();
        assertThat(lobby.getGameId()).isEqualTo("game-123");
        assertThat(lobby.getHostUserId()).isEqualTo("host-user");
        assertThat(lobby.getName()).isEqualTo("Test Lobby");
        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.WAITING);
        assertThat(lobby.getMinPlayers()).isEqualTo(2);
        assertThat(lobby.getMaxPlayers()).isEqualTo(4);
        assertThat(lobby.getParticipantIds()).containsExactly("host-user");
        assertThat(lobby.getCreatedAt()).isNotNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void createLobby_withInvalidGameId_throwsException(String gameId) {
        assertThatThrownBy(() -> new Lobby(gameId, "host-user", "Test Lobby", 2, 4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Game ID cannot be null or empty");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void createLobby_withInvalidHostUserId_throwsException(String hostUserId) {
        assertThatThrownBy(() -> new Lobby("game-123", hostUserId, "Test Lobby", 2, 4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Host user ID cannot be null or empty");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void createLobby_withInvalidName_throwsException(String name) {
        assertThatThrownBy(() -> new Lobby("game-123", "host-user", name, 2, 4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lobby name cannot be null or empty");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void createLobby_withInvalidMinPlayers_throwsException(int minPlayers) {
        assertThatThrownBy(() -> new Lobby("game-123", "host-user", "Test Lobby", minPlayers, 4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Min players must be at least 1");
    }

    @Test
    void createLobby_withMaxPlayersLessThanMinPlayers_throwsException() {
        assertThatThrownBy(() -> new Lobby("game-123", "host-user", "Test Lobby", 4, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Max players must be >= min players");
    }

    @Test
    void addParticipant_validUser_addsSuccessfully() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        lobby.addParticipant("user-2");

        assertThat(lobby.getParticipantIds()).containsExactly("host-user", "user-2");
        assertThat(lobby.getCurrentPlayerCount()).isEqualTo(2);
    }

    @Test
    void addParticipant_fillsLobby_changesStatusToFull() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 2);

        lobby.addParticipant("user-2");

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.FULL);
        assertThat(lobby.isFull()).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void addParticipant_invalidUserId_throwsException(String userId) {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThatThrownBy(() -> lobby.addParticipant(userId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User ID cannot be null or empty");
    }

    @Test
    void addParticipant_userAlreadyInLobby_throwsException() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThatThrownBy(() -> lobby.addParticipant("host-user"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("User is already in the lobby");
    }

    @Test
    void addParticipant_lobbyIsFull_throwsException() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 2);
        lobby.addParticipant("user-2");

        assertThatThrownBy(() -> lobby.addParticipant("user-3"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Lobby is full");
    }

    @Test
    void addParticipant_lobbyInProgress_throwsException() {
        Lobby lobby = createInProgressLobby();

        assertThatThrownBy(() -> lobby.addParticipant("new-user"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot join lobby with status: IN_PROGRESS");
    }

    @Test
    void removeParticipant_nonHostLeaves_returnsfalse() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.addParticipant("user-2");

        boolean shouldDelete = lobby.removeParticipant("user-2");

        assertThat(shouldDelete).isFalse();
        assertThat(lobby.getParticipantIds()).containsExactly("host-user");
    }

    @Test
    void removeParticipant_hostLeaves_transfersHost() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.addParticipant("user-2");

        boolean shouldDelete = lobby.removeParticipant("host-user");

        assertThat(shouldDelete).isFalse();
        assertThat(lobby.getHostUserId()).isEqualTo("user-2");
        assertThat(lobby.getParticipantIds()).containsExactly("user-2");
    }

    @Test
    void removeParticipant_lastPlayerLeaves_returnsTrue() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 1, 4);

        boolean shouldDelete = lobby.removeParticipant("host-user");

        assertThat(shouldDelete).isTrue();
    }

    @Test
    void removeParticipant_fromFullLobby_changesStatusToWaiting() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 2);
        lobby.addParticipant("user-2");
        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.FULL);

        lobby.removeParticipant("user-2");

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.WAITING);
    }

    @Test
    void removeParticipant_userNotInLobby_throwsException() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThatThrownBy(() -> lobby.removeParticipant("unknown-user"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("User is not in the lobby");
    }

    @Test
    void removeParticipant_lobbyInProgress_throwsException() {
        Lobby lobby = createInProgressLobby();

        assertThatThrownBy(() -> lobby.removeParticipant("user-2"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot leave lobby with status: IN_PROGRESS");
    }

    @Test
    void start_withEnoughPlayers_changesStatusToInProgress() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.addParticipant("user-2");

        lobby.start();

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.IN_PROGRESS);
        assertThat(lobby.getStartedAt()).isNotNull();
    }

    @Test
    void start_notEnoughPlayers_throwsException() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThatThrownBy(() -> lobby.start())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Not enough players to start game");
    }

    @Test
    void start_lobbyAlreadyInProgress_throwsException() {
        Lobby lobby = createInProgressLobby();

        assertThatThrownBy(() -> lobby.start())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Lobby must be FULL or WAITING to start");
    }

    @Test
    void complete_inProgressLobby_changesStatusToCompleted() {
        Lobby lobby = createInProgressLobby();

        lobby.complete();

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.COMPLETED);
        assertThat(lobby.getEndedAt()).isNotNull();
    }

    @Test
    void complete_withWinnerAndLoser_setsResults() {
        Lobby lobby = createInProgressLobby();

        lobby.complete("host-user", "user-2");

        assertThat(lobby.getStatus()).isEqualTo(LobbyStatus.COMPLETED);
        assertThat(lobby.getWinnerId()).isEqualTo("host-user");
        assertThat(lobby.getLoserId()).isEqualTo("user-2");
    }

    @Test
    void complete_notInProgress_throwsException() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThatThrownBy(() -> lobby.complete())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Lobby must be IN_PROGRESS to complete");
    }

    @Test
    void isHost_returnsCorrectValue() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThat(lobby.isHost("host-user")).isTrue();
        assertThat(lobby.isHost("other-user")).isFalse();
    }

    @Test
    void canStart_withEnoughPlayers_returnsTrue() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.addParticipant("user-2");

        assertThat(lobby.canStart()).isTrue();
    }

    @Test
    void canStart_withNotEnoughPlayers_returnsFalse() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThat(lobby.canStart()).isFalse();
    }

    @Test
    void markPlayerReady_setsPlayerAsReady() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        lobby.markPlayerReady("host-user", true);

        assertThat(lobby.isPlayerReady("host-user")).isTrue();
        assertThat(lobby.getReadyParticipantIds()).contains("host-user");
    }

    @Test
    void markPlayerReady_unsetsPlayerReady() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.markPlayerReady("host-user", true);

        lobby.markPlayerReady("host-user", false);

        assertThat(lobby.isPlayerReady("host-user")).isFalse();
        assertThat(lobby.getReadyParticipantIds()).doesNotContain("host-user");
    }

    @Test
    void markPlayerReady_userNotInLobby_throwsException() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        assertThatThrownBy(() -> lobby.markPlayerReady("unknown-user", true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("User is not in the lobby");
    }

    @Test
    void markPlayerReady_lobbyInProgress_throwsException() {
        Lobby lobby = createInProgressLobby();

        assertThatThrownBy(() -> lobby.markPlayerReady("host-user", true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot change ready state with status: IN_PROGRESS");
    }

    @Test
    void areAllPlayersReady_whenAllReady_returnsTrue() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.addParticipant("user-2");
        lobby.markPlayerReady("host-user", true);
        lobby.markPlayerReady("user-2", true);

        assertThat(lobby.areAllPlayersReady()).isTrue();
    }

    @Test
    void areAllPlayersReady_whenNotAllReady_returnsFalse() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.addParticipant("user-2");
        lobby.markPlayerReady("host-user", true);

        assertThat(lobby.areAllPlayersReady()).isFalse();
    }

    @Test
    void areAllPlayersReady_whenNotEnoughPlayers_returnsFalse() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.markPlayerReady("host-user", true);

        assertThat(lobby.areAllPlayersReady()).isFalse();
    }

    @ParameterizedTest
    @MethodSource("shouldAutoStartTestCases")
    void shouldAutoStart_variousScenarios(Lobby lobby, boolean expectedResult) {
        assertThat(lobby.shouldAutoStart()).isEqualTo(expectedResult);
    }

    @Test
    void updateExternalGameId_setsValue() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);

        lobby.updateExternalGameId("external-game-456");

        assertThat(lobby.getExternalGameId()).isEqualTo("external-game-456");
    }

    @Test
    void getParticipantIds_returnsUnmodifiableList() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        List<String> participants = lobby.getParticipantIds();

        assertThatThrownBy(() -> participants.add("new-user"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void getReadyParticipantIds_returnsUnmodifiableList() {
        Lobby lobby = new Lobby("game-123", "host-user", "Test Lobby", 2, 4);
        lobby.markPlayerReady("host-user", true);
        List<String> readyParticipants = lobby.getReadyParticipantIds();

        assertThatThrownBy(() -> readyParticipants.add("new-user"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void lobbyEquality_basedOnLobbyId() {
        Lobby lobby1 = Lobby.reconstruct(
                LobbyId.of("lobby-123"),
                "game-123",
                null,
                "host-user",
                "Test Lobby 1",
                LobbyStatus.WAITING,
                2, 4,
                List.of("host-user"),
                List.of(),
                LocalDateTime.now(),
                null, null, null, null, null
        );

        Lobby lobby2 = Lobby.reconstruct(
                LobbyId.of("lobby-123"),
                "different-game",
                null,
                "different-host",
                "Test Lobby 2",
                LobbyStatus.FULL,
                1, 8,
                List.of("different-host"),
                List.of(),
                LocalDateTime.now(),
                null, null, null, null, null
        );

        Lobby lobby3 = Lobby.reconstruct(
                LobbyId.of("lobby-456"),
                "game-123",
                null,
                "host-user",
                "Test Lobby 1",
                LobbyStatus.WAITING,
                2, 4,
                List.of("host-user"),
                List.of(),
                LocalDateTime.now(),
                null, null, null, null, null
        );

        assertThat(lobby1).isEqualTo(lobby2);
        assertThat(lobby1).isNotEqualTo(lobby3);
        assertThat(lobby1.hashCode()).isEqualTo(lobby2.hashCode());
    }

    private Lobby createInProgressLobby() {
        return Lobby.reconstruct(
                LobbyId.of("lobby-123"),
                "game-123",
                null,
                "host-user",
                "Test Lobby",
                LobbyStatus.IN_PROGRESS,
                2, 4,
                List.of("host-user", "user-2"),
                List.of(),
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now().minusMinutes(5),
                null, null, null, null
        );
    }
}
