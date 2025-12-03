package be.kdg.ip3.arc.lobby;

import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.application.LobbyService;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyId;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.exceptions.InvalidLobbyStateException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LobbyServiceSociableTest {

    LobbyService lobbyService;

    @Mock
    LobbyRepository lobbyRepository;

    @Captor
    ArgumentCaptor<Lobby> lobbyCaptor;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyService(lobbyRepository);
    }

    @Test
    void createLobby_createsAndSavesLobby() {
        CreateLobbyRequest request = new CreateLobbyRequest("game-123", "Test Lobby", 2, 4);
        String hostUserId = "user-host-123";

        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.createLobby(hostUserId, request);

        assertThat(result).isNotNull();
        assertThat(result.getGameId()).isEqualTo("game-123");
        assertThat(result.getName()).isEqualTo("Test Lobby");
        assertThat(result.getHostUserId()).isEqualTo(hostUserId);
        assertThat(result.getMinPlayers()).isEqualTo(2);
        assertThat(result.getMaxPlayers()).isEqualTo(4);
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.WAITING);
        assertThat(result.getParticipantIds()).containsExactly(hostUserId);

        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void joinLobby_whenLobbyExists_addsUserToParticipants() {
        String lobbyId = "lobby-123";
        String userId = "user-456";
        Lobby existingLobby = createTestLobby(lobbyId, "host-user", 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(existingLobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.joinLobby(lobbyId, userId);

        assertThat(result.getParticipantIds()).contains(userId);
        assertThat(result.getCurrentPlayerCount()).isEqualTo(2);

        verify(lobbyRepository).save(lobbyCaptor.capture());
        assertThat(lobbyCaptor.getValue().getParticipantIds()).contains(userId);
    }

    @Test
    void joinLobby_whenLobbyNotFound_throwsException() {
        String lobbyId = "non-existent-lobby";
        String userId = "user-456";

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lobbyService.joinLobby(lobbyId, userId))
                .isInstanceOf(LobbyNotFoundException.class)
                .hasMessageContaining("Lobby with ID " + lobbyId + " not found");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void joinLobby_whenLobbyIsFull_throwsException() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby fullLobby = createTestLobby(lobbyId, hostUser, 2, 2);
        fullLobby.addParticipant("user-2");

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(fullLobby));

        assertThatThrownBy(() -> lobbyService.joinLobby(lobbyId, "user-3"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Lobby is full");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void joinLobby_whenUserAlreadyInLobby_throwsException() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThatThrownBy(() -> lobbyService.joinLobby(lobbyId, hostUser))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("User is already in the lobby");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void leaveLobby_whenNotHost_removesUserAndSaves() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String leavingUser = "user-456";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(leavingUser);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.leaveLobby(lobbyId, leavingUser);

        assertThat(result).isNotNull();
        assertThat(result.getParticipantIds()).doesNotContain(leavingUser);
        assertThat(result.getHostUserId()).isEqualTo(hostUser);

        verify(lobbyRepository).save(any(Lobby.class));
        verify(lobbyRepository, never()).delete(any());
    }

    @Test
    void leaveLobby_whenHostLeaves_transfersHostToNextPlayer() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String nextUser = "user-456";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(nextUser);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.leaveLobby(lobbyId, hostUser);

        assertThat(result).isNotNull();
        assertThat(result.getHostUserId()).isEqualTo(nextUser);
        assertThat(result.getParticipantIds()).doesNotContain(hostUser);

        verify(lobbyRepository).save(any(Lobby.class));
        verify(lobbyRepository, never()).delete(any());
    }

    @Test
    void leaveLobby_whenLastPlayerLeaves_deletesLobby() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 1, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        Lobby result = lobbyService.leaveLobby(lobbyId, hostUser);

        assertThat(result).isNull();

        verify(lobbyRepository).delete(lobby);
        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void leaveLobby_whenLobbyNotFound_throwsException() {
        String lobbyId = "non-existent-lobby";

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lobbyService.leaveLobby(lobbyId, "user-123"))
                .isInstanceOf(LobbyNotFoundException.class)
                .hasMessageContaining("Lobby with ID " + lobbyId + " not found");
    }

    @Test
    void startGame_whenHostStartsWithEnoughPlayers_changesStatusToInProgress() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant("user-2");

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.startGame(lobbyId, hostUser);

        assertThat(result.getStatus()).isEqualTo(LobbyStatus.IN_PROGRESS);
        assertThat(result.getStartedAt()).isNotNull();

        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void startGame_whenNonHostTriesToStart_throwsUnauthorizedException() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String otherUser = "other-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(otherUser);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThatThrownBy(() -> lobbyService.startGame(lobbyId, otherUser))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Only the host can start the game");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void startGame_whenNotEnoughPlayers_throwsException() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThatThrownBy(() -> lobbyService.startGame(lobbyId, hostUser))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Not enough players to start game");

        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void completeLobby_whenInProgress_changesStatusToCompleted() {
        String lobbyId = "lobby-123";
        Lobby lobby = createInProgressLobby(lobbyId, "host-user", 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.completeLobby(lobbyId);

        assertThat(result.getStatus()).isEqualTo(LobbyStatus.COMPLETED);
        assertThat(result.getEndedAt()).isNotNull();

        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void completeLobby_withWinnerAndLoser_setsResultsCorrectly() {
        String lobbyId = "lobby-123";
        String winnerId = "winner-user";
        String loserId = "loser-user";
        Lobby lobby = createInProgressLobby(lobbyId, "host-user", 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.completeLobby(lobbyId, winnerId, loserId);

        assertThat(result.getStatus()).isEqualTo(LobbyStatus.COMPLETED);
        assertThat(result.getWinnerId()).isEqualTo(winnerId);
        assertThat(result.getLoserId()).isEqualTo(loserId);

        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void deleteLobby_whenHostDeletes_deletesLobby() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThatCode(() -> lobbyService.deleteLobby(lobbyId, hostUser))
                .doesNotThrowAnyException();

        verify(lobbyRepository).delete(lobby);
    }

    @Test
    void deleteLobby_whenNonHostTriesToDelete_throwsUnauthorizedException() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String otherUser = "other-user";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThatThrownBy(() -> lobbyService.deleteLobby(lobbyId, otherUser))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Only the host can delete the lobby");

        verify(lobbyRepository, never()).delete(any());
    }

    @Test
    void deleteLobby_whenLobbyIsInProgress_throwsInvalidStateException() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        Lobby lobby = createInProgressLobby(lobbyId, hostUser, 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        assertThatThrownBy(() -> lobbyService.deleteLobby(lobbyId, hostUser))
                .isInstanceOf(InvalidLobbyStateException.class)
                .hasMessage("Cannot delete a lobby that is in progress");

        verify(lobbyRepository, never()).delete(any());
    }

    @Test
    void markPlayerReady_setsPlayerAsReady() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String player2 = "user-456";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(player2);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.markPlayerReady(lobbyId, player2, true);

        assertThat(result.isPlayerReady(player2)).isTrue();
        assertThat(result.getReadyParticipantIds()).contains(player2);

        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void markPlayerReady_setsPlayerAsNotReady() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String player2 = "user-456";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(player2);
        lobby.markPlayerReady(player2, true);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.markPlayerReady(lobbyId, player2, false);

        assertThat(result.isPlayerReady(player2)).isFalse();
        assertThat(result.getReadyParticipantIds()).doesNotContain(player2);

        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void getLobbiesForGame_returnsAllLobbiesForGameWhenNoStatusFilter() {
        String gameId = "game-123";
        Lobby lobby1 = createTestLobby("lobby-1", "host-1", 2, 4);
        Lobby lobby2 = createTestLobby("lobby-2", "host-2", 2, 4);
        List<Lobby> lobbies = List.of(lobby1, lobby2);

        when(lobbyRepository.findByGameId(gameId)).thenReturn(lobbies);

        List<Lobby> result = lobbyService.getLobbiesForGame(gameId, null);

        assertThat(result).hasSize(2);
        verify(lobbyRepository).findByGameId(gameId);
        verify(lobbyRepository, never()).findByGameIdAndStatus(any(), any());
    }

    @Test
    void getLobbiesForGame_filtersLobbiesByStatus() {
        String gameId = "game-123";
        LobbyStatus status = LobbyStatus.WAITING;
        Lobby lobby = createTestLobby("lobby-1", "host-1", 2, 4);
        List<Lobby> lobbies = List.of(lobby);

        when(lobbyRepository.findByGameIdAndStatus(gameId, status)).thenReturn(lobbies);

        List<Lobby> result = lobbyService.getLobbiesForGame(gameId, status);

        assertThat(result).hasSize(1);
        verify(lobbyRepository).findByGameIdAndStatus(gameId, status);
        verify(lobbyRepository, never()).findByGameId(any());
    }

    @Test
    void getLobbyById_whenExists_returnsLobby() {
        String lobbyId = "lobby-123";
        Lobby lobby = createTestLobby(lobbyId, "host-user", 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        Lobby result = lobbyService.getLobbyById(lobbyId);

        assertThat(result).isNotNull();
        assertThat(result.getLobbyId().id()).isEqualTo(lobbyId);
    }

    @Test
    void getLobbyById_whenNotExists_returnsNull() {
        String lobbyId = "non-existent-lobby";

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());

        Lobby result = lobbyService.getLobbyById(lobbyId);

        assertThat(result).isNull();
    }

    @Test
    void getLobby_whenNotExists_throwsException() {
        String lobbyId = "non-existent-lobby";

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lobbyService.getLobby(lobbyId))
                .isInstanceOf(LobbyNotFoundException.class)
                .hasMessageContaining("Lobby with ID " + lobbyId + " not found");
    }

    @Test
    void setExternalGameId_updatesExternalGameId() {
        String lobbyId = "lobby-123";
        String externalGameId = "external-game-456";
        Lobby lobby = createTestLobby(lobbyId, "host-user", 2, 4);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.setExternalGameId(lobbyId, externalGameId);

        assertThat(result.getExternalGameId()).isEqualTo(externalGameId);
        verify(lobbyRepository).save(any(Lobby.class));
    }

    @Test
    void getLobbyByExternalGameId_whenExists_returnsLobby() {
        String externalGameId = "external-game-456";
        Lobby lobby = createTestLobby("lobby-123", "host-user", 2, 4);

        when(lobbyRepository.findByExternalGameId(externalGameId)).thenReturn(Optional.of(lobby));

        Lobby result = lobbyService.getLobbyByExternalGameId(externalGameId);

        assertThat(result).isNotNull();
    }

    @Test
    void getLobbyByExternalGameId_whenNotExists_returnsNull() {
        String externalGameId = "non-existent-external-game";

        when(lobbyRepository.findByExternalGameId(externalGameId)).thenReturn(Optional.empty());

        Lobby result = lobbyService.getLobbyByExternalGameId(externalGameId);

        assertThat(result).isNull();
    }

    @Test
    void checkAutoStart_whenAllPlayersReady_startsGame() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String player2 = "user-456";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(player2);
        lobby.markPlayerReady(hostUser, true);
        lobby.markPlayerReady(player2, true);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));
        when(lobbyRepository.save(any(Lobby.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lobby result = lobbyService.checkAutoStart(lobbyId);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(LobbyStatus.IN_PROGRESS);
    }

    @Test
    void checkAutoStart_whenNotAllPlayersReady_returnsNull() {
        String lobbyId = "lobby-123";
        String hostUser = "host-user";
        String player2 = "user-456";
        Lobby lobby = createTestLobby(lobbyId, hostUser, 2, 4);
        lobby.addParticipant(player2);
        lobby.markPlayerReady(hostUser, true);

        when(lobbyRepository.findById(lobbyId)).thenReturn(Optional.of(lobby));

        Lobby result = lobbyService.checkAutoStart(lobbyId);

        assertThat(result).isNull();
        verify(lobbyRepository, never()).save(any());
    }

    @Test
    void findRecentCompletedLobbyByPlayers_returnsMatchingLobby() {
        List<String> playerIds = List.of("player-1", "player-2");
        Lobby completedLobby = createCompletedLobbyWithPlayers("lobby-123", playerIds);

        when(lobbyRepository.findByStatusOrderByEndedAtDesc(LobbyStatus.COMPLETED))
                .thenReturn(List.of(completedLobby));

        Lobby result = lobbyService.findRecentCompletedLobbyByPlayers(playerIds);

        assertThat(result).isNotNull();
        assertThat(result.getLobbyId().id()).isEqualTo("lobby-123");
    }

    @Test
    void findRecentCompletedLobbyByPlayers_whenNoMatch_returnsNull() {
        List<String> playerIds = List.of("player-1", "player-2");
        Lobby otherLobby = createCompletedLobbyWithPlayers("lobby-other", List.of("player-3", "player-4"));

        when(lobbyRepository.findByStatusOrderByEndedAtDesc(LobbyStatus.COMPLETED))
                .thenReturn(List.of(otherLobby));

        Lobby result = lobbyService.findRecentCompletedLobbyByPlayers(playerIds);

        assertThat(result).isNull();
    }

    @Test
    void findRecentCompletedLobbyByPlayers_withEmptyList_returnsNull() {
        Lobby result = lobbyService.findRecentCompletedLobbyByPlayers(List.of());

        assertThat(result).isNull();
        verify(lobbyRepository, never()).findByStatusOrderByEndedAtDesc(any());
    }

    @Test
    void findRecentCompletedLobbyByPlayers_withNull_returnsNull() {
        Lobby result = lobbyService.findRecentCompletedLobbyByPlayers(null);

        assertThat(result).isNull();
        verify(lobbyRepository, never()).findByStatusOrderByEndedAtDesc(any());
    }

    private Lobby createTestLobby(String lobbyId, String hostUserId, int minPlayers, int maxPlayers) {
        return Lobby.reconstruct(
                LobbyId.of(lobbyId),
                "game-123",
                null,
                hostUserId,
                "Test Lobby",
                LobbyStatus.WAITING,
                minPlayers,
                maxPlayers,
                List.of(hostUserId),
                List.of(),
                LocalDateTime.now(),
                null,
                null,
                null,
                null,
                null
        );
    }

    private Lobby createInProgressLobby(String lobbyId, String hostUserId, int minPlayers, int maxPlayers) {
        return Lobby.reconstruct(
                LobbyId.of(lobbyId),
                "game-123",
                null,
                hostUserId,
                "Test Lobby",
                LobbyStatus.IN_PROGRESS,
                minPlayers,
                maxPlayers,
                List.of(hostUserId, "user-2"),
                List.of(),
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now().minusMinutes(5),
                null,
                null,
                null,
                null
        );
    }

    private Lobby createCompletedLobbyWithPlayers(String lobbyId, List<String> playerIds) {
        String hostUserId = playerIds.isEmpty() ? "host-user" : playerIds.get(0);
        return Lobby.reconstruct(
                LobbyId.of(lobbyId),
                "game-123",
                null,
                hostUserId,
                "Test Lobby",
                LobbyStatus.COMPLETED,
                2,
                4,
                playerIds,
                List.of(),
                LocalDateTime.now().minusMinutes(30),
                LocalDateTime.now().minusMinutes(20),
                LocalDateTime.now().minusMinutes(5),
                null,
                null,
                null
        );
    }
}
