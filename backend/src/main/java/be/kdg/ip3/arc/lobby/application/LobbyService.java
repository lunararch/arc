package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class LobbyService implements LobbyFacade {

    private final LobbyRepository lobbyRepository;
    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);

    public LobbyService(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    @Override
    public Lobby createLobby(ProfileId hostUserId, GameId gameId, String name, int minPlayers, int maxPlayers) {
        log.info("Creating lobby for game {} by user {}", gameId, hostUserId);
        final Lobby lobby = new Lobby(gameId, hostUserId, name, minPlayers, maxPlayers);
        return lobbyRepository.save(lobby);
    }


    public Lobby joinLobby(LobbyId lobbyId, ProfileId userId) {
        log.info("User {} attempting to join lobby {}", userId, lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        lobby.addParticipant(userId);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("User {} joined lobby {} successfully", userId, lobbyId);
        return updatedLobby;

    }


    public Lobby leaveLobby(LobbyId lobbyId, ProfileId userId) {
        log.info("User {} attempting to leave lobby {}", userId, lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        boolean shouldDelete = lobby.removeParticipant(userId);

        if (shouldDelete) {
            lobbyRepository.delete(lobby);
            log.info("Lobby {} deleted as it became empty", lobbyId);
            return null;
        }

        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("User {} left lobby {} successfully", userId, lobbyId);
        return updatedLobby;
    }

    public Lobby startGame(LobbyId lobbyId, ProfileId userId) {
        log.info("User {} attempting to start game in lobby {}", userId, lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        lobby.startByHost(userId);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("Game started in lobby {}", lobbyId);
        return updatedLobby;

    }

    @Override
    public Lobby completeLobby(LobbyId lobbyId) {
        log.info("Completing lobby {}", lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        lobby.complete();
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("Lobby {} completed", lobbyId);
        return updatedLobby;
    }

    @Override
    public Lobby completeLobby(LobbyId lobbyId, ProfileId winnerId, ProfileId loserId) {
        log.info("Completing lobby {} with winner={}, loser={}", lobbyId, winnerId, loserId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        lobby.complete(winnerId, loserId);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("Lobby {} completed with results", lobbyId);
        return updatedLobby;
    }

    @Override
    public List<Lobby> getLobbiesForGame(GameId gameId, LobbyStatus status) {
        log.debug("Fetching lobbies for game {} with status {}", gameId, status);

        if (status != null) {
            return lobbyRepository.findByGameIdAndStatus(gameId, status);
        }
        return lobbyRepository.findByGameId(gameId);
    }

    @Override
    public Lobby getLobbyById(LobbyId lobbyId) {
        log.debug("Fetching lobby by ID: {}", lobbyId);
        return lobbyRepository.findById(lobbyId)
                .orElse(null);
    }


    @Override
    public Lobby getLobby(LobbyId lobbyId) {
        log.debug("Fetching lobby {}", lobbyId);

        return lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));
    }


    public void deleteLobby(LobbyId lobbyId, ProfileId userId) {
        log.info("User {} attempting to delete lobby {}", userId, lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        lobby.validateCanBeDeleted(userId);

        lobbyRepository.delete(lobby);
        log.info("Lobby {} deleted", lobbyId);
    }

    public Lobby markPlayerReady(LobbyId lobbyId, ProfileId userId, boolean ready) {
        log.info("User {} setting ready={} in lobby {}", userId, ready, lobbyId);

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        lobby.markPlayerReady(userId, ready);
        Lobby updatedLobby = lobbyRepository.save(lobby);
        log.info("User {} ready status updated in lobby {}", userId, lobbyId);
        return updatedLobby;

    }

    public Lobby checkAutoStart(LobbyId lobbyId) {
        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));

        if (lobby.shouldAutoStart()) {
            log.info("Auto-starting lobby {}", lobbyId);
            lobby.start();
            return lobbyRepository.save(lobby);
        }

        return null;
    }

    @Override
    public Lobby updateExternalGameId(LobbyId lobbyId, GameId externalGameId) {
        log.debug("Setting external game ID {} for lobby {}", externalGameId, lobbyId);
        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby with ID " + lobbyId + " not found"));
        
        lobby.updateExternalGameId(externalGameId);
        return lobbyRepository.save(lobby);
    }

    @Override
    public Lobby getLobbyByExternalGameId(GameId externalGameId) {
        log.debug("Fetching lobby by external game ID: {}", externalGameId);
        return lobbyRepository.findByExternalGameId(externalGameId)
                .orElse(null);
    }

    @Override
    public Lobby findRecentCompletedLobbyByPlayers(List<ProfileId> playerIds) {
        if (playerIds == null || playerIds.isEmpty()) {
            log.debug("No player IDs provided for lobby search");
            return null;
        }
        
        log.info("Searching for completed lobby with players: {}", playerIds);
        
        List<Lobby> completedLobbies = lobbyRepository.findByStatusOrderByEndedAtDesc(LobbyStatus.COMPLETED);
        log.info("Found {} completed lobbies", completedLobbies.size());
        
        for (Lobby lobby : completedLobbies) {
            List<ProfileId> lobbyPlayers = lobby.getParticipantIds();
            
            boolean allPlayersMatch = true;
            for (ProfileId playerId : playerIds) {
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

    @Override
    public int countPlayersInGame(GameId gameId) {
        return lobbyRepository.countPlayersInGameByGameId(gameId);
    }
}
