package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyId;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import be.kdg.ip3.arc.lobby.exceptions.InvalidLobbyStateException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyFullException;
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

        try {
            lobby.addParticipant(userId);
            Lobby updatedLobby = lobbyRepository.save(lobby);
            log.info("User {} joined lobby {} successfully", userId, lobbyIdValue);
            return updatedLobby;
        } catch (IllegalStateException e) {
            if (e.getMessage().contains("full")) {
                throw new LobbyFullException("Lobby is full");
            } else if (e.getMessage().contains("status")) {
                throw new InvalidLobbyStateException("Cannot join lobby with status: " + lobby.getStatus());
            } else if (e.getMessage().contains("already in the lobby")) {
                throw new InvalidLobbyStateException("User is already in the lobby");
            }
            throw e;
        }
    }


    public Lobby leaveLobby(String lobbyIdValue, String userId) {
        log.info("User {} attempting to leave lobby {}", userId, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        try {
            boolean shouldDelete = lobby.removeParticipant(userId);

            if (shouldDelete) {
                lobbyRepository.delete(lobby);
                log.info("Lobby {} deleted as it became empty", lobbyIdValue);
                return null;
            }

            Lobby updatedLobby = lobbyRepository.save(lobby);
            log.info("User {} left lobby {} successfully", userId, lobbyIdValue);
            return updatedLobby;
        } catch (IllegalStateException e) {
            throw new InvalidLobbyStateException(e.getMessage());
        }
    }

    public Lobby startGame(String lobbyIdValue, String userId) {
        log.info("User {} attempting to start game in lobby {}", userId, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        if (!lobby.isHost(userId)) {
            throw new UnauthorizedException("Only the host can start the game");
        }

        try {
            lobby.start();
            Lobby updatedLobby = lobbyRepository.save(lobby);
            log.info("Game started in lobby {}", lobbyIdValue);
            return updatedLobby;
        } catch (IllegalStateException e) {
            throw new InvalidLobbyStateException(e.getMessage());
        }
    }

    public Lobby completeLobby(String lobbyIdValue) {
        log.info("Completing lobby {}", lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        try {
            lobby.complete();
            Lobby updatedLobby = lobbyRepository.save(lobby);
            log.info("Lobby {} completed", lobbyIdValue);
            return updatedLobby;
        } catch (IllegalStateException e) {
            throw new InvalidLobbyStateException(e.getMessage());
        }
    }

    public List<Lobby> getLobbiesForGame(String gameId, LobbyStatus status) {
        log.debug("Fetching lobbies for game {} with status {}", gameId, status);

        if (status != null) {
            return lobbyRepository.findByGameIdAndStatus(gameId, status);
        }
        return lobbyRepository.findByGameId(gameId);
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

    public Lobby setPlayerReady(String lobbyIdValue, String userId, boolean ready) {
        log.info("User {} setting ready={} in lobby {}", userId, ready, lobbyIdValue);

        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        try {
            lobby.setPlayerReady(userId, ready);
            Lobby updatedLobby = lobbyRepository.save(lobby);
            log.info("User {} ready status updated in lobby {}", userId, lobbyIdValue);
            return updatedLobby;
        } catch (IllegalStateException e) {
            throw new InvalidLobbyStateException(e.getMessage());
        }
    }

    public Lobby checkAutoStart(String lobbyIdValue) {
        LobbyId lobbyId = LobbyId.of(lobbyIdValue);
        Lobby lobby = lobbyRepository.findById(lobbyId.id())
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyIdValue + " not found"));

        if (lobby.shouldAutoStart()) {
            log.info("Auto-starting lobby {}", lobbyIdValue);
            try {
                lobby.start();
                return lobbyRepository.save(lobby);
            } catch (IllegalStateException e) {
                log.warn("Failed to auto-start lobby {}: {}", lobbyIdValue, e.getMessage());
                return null;
            }
        }

        return null;
    }
}
