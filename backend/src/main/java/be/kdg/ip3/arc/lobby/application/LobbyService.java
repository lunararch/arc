package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyId;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import be.kdg.ip3.arc.lobby.exceptions.InvalidLobbyStateException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.UnauthorizedException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);

    public LobbyService(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }


    public Lobby createLobby(String hostUserId, CreateLobbyRequest request) {
        log.info("Creating lobby for game {} by user {}", request.gameId(), hostUserId);
        final Lobby lobby = convertToLobby(hostUserId, request);
        return lobbyRepository.save(lobby);

    }

    private Lobby convertToLobby(String hostUserId, CreateLobbyRequest request) {
        return new Lobby(
                request.gameId(), hostUserId, request.name(),
                request.minPlayers(), request.maxPlayers()
        );
    }


    public Lobby joinLobby(String lobbyIdValue, String userId) {
        log.info("User {} attempting to join lobby {}", userId, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        lobby.addParticipant(userId);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("User {} joined lobby {} successfully", userId, lobbyIdValue);
        return updatedLobby;

    }


    public Lobby leaveLobby(String lobbyIdValue, String userId) {
        log.info("User {} attempting to leave lobby {}", userId, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        boolean shouldDelete = lobby.removeParticipant(userId);

        if (shouldDelete) {
            lobbyRepository.delete(lobby);
            log.info("Lobby {} deleted as it became empty", lobbyIdValue);
            return null;
        }

        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("User {} left lobby {} successfully", userId, lobbyIdValue);
        return updatedLobby;
    }

    public Lobby startGame(String lobbyIdValue, String userId) {
        log.info("User {} attempting to start game in lobby {}", userId, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        if (!lobby.isHost(userId)) {
            throw new UnauthorizedException("Only the host can start the game");
        }
        lobby.start();
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("Game started in lobby {}", lobbyIdValue);
        return updatedLobby;

    }

    public Lobby completeLobby(String lobbyIdValue) {
        log.info("Completing lobby {}", lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        lobby.complete();
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("Lobby {} completed", lobbyIdValue);
        return updatedLobby;
    }

    public Lobby completeLobby(String lobbyIdValue, String winnerId, String loserId) {
        log.info("Completing lobby {} with winner={}, loser={}", lobbyIdValue, winnerId, loserId);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        lobby.complete(winnerId, loserId);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("Lobby {} completed with results", lobbyIdValue);
        return updatedLobby;
    }

    public List<Lobby> getLobbiesForGame(String gameId, LobbyStatus status) {
        log.debug("Fetching lobbies for game {} with status {}", gameId, status);

        if (status != null) {
            return lobbyRepository.findByGameIdAndStatus(gameId, status);
        }
        return lobbyRepository.findByGameId(gameId);
    }

    public Lobby getLobbyById(String lobbyIdValue) {
        log.debug("Fetching lobby by ID: {}", lobbyIdValue);
        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        return lobbyRepository.findById(lobbyId.id())
                .orElse(null);
    }


    public Lobby getLobby(String lobbyIdValue) {
        log.debug("Fetching lobby {}", lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        return lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));
    }


    public void deleteLobby(String lobbyIdValue, String userId) {
        log.info("User {} attempting to delete lobby {}", userId, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        if (!lobby.isHost(userId)) {
            throw new UnauthorizedException("Only the host can delete the lobby");
        }

        if (lobby.getStatus() == LobbyStatus.IN_PROGRESS) {
            throw new InvalidLobbyStateException("Cannot delete a lobby that is in progress");
        }

        lobbyRepository.delete(lobby);
        log.info("Lobby {} deleted", lobbyIdValue);
    }

    public Lobby markPlayerReady(String lobbyIdValue, String userId, boolean ready) {
        log.info("User {} setting ready={} in lobby {}", userId, ready, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        lobby.markPlayerReady(userId, ready);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("User {} ready status updated in lobby {}", userId, lobbyIdValue);
        return updatedLobby;

    }

    public Lobby checkAutoStart(String lobbyIdValue) {
        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        if (lobby.shouldAutoStart()) {
            log.info("Auto-starting lobby {}", lobbyIdValue);
            lobby.start();
            return lobbyRepository.save(lobby);
        }

        return null;
    }

    public Lobby setExternalGameId(String lobbyIdValue, String externalGameId) {
        log.debug("Setting external game ID {} for lobby {}", externalGameId, lobbyIdValue);
        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));
        
        lobby.putExternalGameId(externalGameId);
        return lobbyRepository.save(lobby);
    }

    public Lobby getLobbyByExternalGameId(String externalGameId) {
        log.debug("Fetching lobby by external game ID: {}", externalGameId);
        return lobbyRepository.findByExternalGameId(externalGameId)
                .orElse(null);
    }

    public Lobby findRecentCompletedLobbyByPlayers(List<String> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            log.debug("No player IDs provided for lobby search");
            return null;
        }
        
        log.info("Searching for completed lobby with players: {}", playerIds);
        
        List<Lobby> completedLobbies = lobbyRepository.findByStatusOrderByEndedAtDesc(LobbyStatus.COMPLETED);
        log.info("Found {} completed lobbies", completedLobbies.size());
        
        for (Lobby lobby : completedLobbies) {
            List<String> lobbyPlayers = lobby.getParticipantIds();
            
            boolean allPlayersMatch = true;
            for (String playerId : playerIds) {
                if (!lobbyPlayers.contains(playerId)) {
                    allPlayersMatch = false;
                    break;
                }
            }
            
            if (allPlayersMatch) {
                log.info("Found matching lobby {} with gameId {}", lobby.getLobbyId().id(), lobby.getGameId());
                return lobby;
            }
        }
        
        log.warn("No matching lobby found for players: {}", playerIds);
        return null;
    }
}
