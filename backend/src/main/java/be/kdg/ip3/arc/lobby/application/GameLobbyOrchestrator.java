package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import be.kdg.ip3.arc.messaging.events.GameEndedEvent;
import be.kdg.ip3.arc.messaging.events.GameStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameLobbyOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(GameLobbyOrchestrator.class);

    private final LobbyService lobbyService;
    private final GameRegistrationResolver registrationResolver;
    private final LobbyCreator lobbyCreator;

    public GameLobbyOrchestrator(LobbyService lobbyService,
                                 GameRegistrationResolver registrationResolver,
                                 LobbyCreator lobbyCreator) {
        this.lobbyService = lobbyService;
        this.registrationResolver = registrationResolver;
        this.lobbyCreator = lobbyCreator;
    }

    public void processGameStarted(GameStartedEvent event) {
        if (event == null || event.getGameId() == null) return;

        boolean isLobbyBased = event.getGameId().startsWith("lobby-");

        if (isLobbyBased) {
            Lobby existing = lobbyService.getLobbyById(event.getGameId());
            if (existing != null) {
                lobbyService.setExternalGameId(existing.getLobbyId().id(), event.getGameId());
                if (existing.getStatus() != LobbyStatus.IN_PROGRESS) {
                    try {
                        lobbyService.startGame(existing.getLobbyId().id(), existing.getHostUserId());
                    } catch (Exception ignored) {
                    }
                }
                return;
            }
        }

        List<Lobby> found = lobbyService.getLobbiesForGame(event.getGameId(), null);
        if (found != null && !found.isEmpty()) return;

        String gameIdForLobby = registrationResolver.resolve(event.getGameType());

        lobbyCreator.createRematchLobby(gameIdForLobby, event.getGameId(), event.getPlayerIds());
    }

    public void processGameEnded(GameEndedEvent event) {
        if (event == null || event.getGameId() == null) return;

        Lobby lobby = lobbyService.getLobbyByExternalGameId(event.getGameId());
        if (lobby != null) {
            try {
                lobbyService.completeLobby(lobby.getLobbyId().id(), event.getWinnerId(), event.getLoserId());
            } catch (IllegalStateException ise) {
                log.debug("Cannot complete lobby {} - {}", lobby.getLobbyId().id(), ise.getMessage());
            }
            return;
        }

        if (event.getGameId().startsWith("lobby-")) {
            Lobby byId = lobbyService.getLobbyById(event.getGameId());
            if (byId != null) {
                try {
                    lobbyService.completeLobby(byId.getLobbyId().id(), event.getWinnerId(), event.getLoserId());
                } catch (IllegalStateException ise) {
                    log.debug("Cannot complete lobby {} - {}", byId.getLobbyId().id(), ise.getMessage());
                }
            }
        }
    }
}
