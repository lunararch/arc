package be.kdg.ip3.arc.messaging.consumer;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.messaging.events.GameEndedEvent;
import be.kdg.ip3.arc.messaging.events.internal.PlatformGameEndedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameEventTranslator {

    private static final Logger log = LoggerFactory.getLogger(GameEventTranslator.class);

    private final LobbyFacade lobbyFacade;
    private final ApplicationEventPublisher eventPublisher;

    public GameEventTranslator(LobbyFacade lobbyFacade, ApplicationEventPublisher eventPublisher) {
        this.lobbyFacade = lobbyFacade;
        this.eventPublisher = eventPublisher;
    }

    public void translateAndPublish(GameEndedEvent externalEvent) {
        log.info("GameEventTranslator.translateAndPublish called for gameId={}",
                externalEvent != null ? externalEvent.getGameId() : "null");
        
        if (externalEvent == null || externalEvent.getGameId() == null) {
            log.warn("Received null or invalid GameEndedEvent, skipping translation");
            return;
        }

        LobbyId lobbyId = resolveLobbyId(externalEvent.getGameId());

        if (lobbyId == null) {
            log.warn("Could not resolve lobbyId for gameId {}, event will have null lobbyId",
                    externalEvent.getGameId());
        } else {
            log.info("Resolved lobbyId={} for gameId={}", lobbyId, externalEvent.getGameId());
        }

        PlatformGameEndedEvent platformEvent = new PlatformGameEndedEvent(
                this,
                lobbyId,
                externalEvent.getGameType(),
                externalEvent.getWinnerId(),
                externalEvent.getLoserId(),
                externalEvent.getResult(),
                externalEvent.getTimestamp()
        );

        log.info("Publishing PlatformGameEndedEvent: {}", platformEvent);
        eventPublisher.publishEvent(platformEvent);
        log.info("PlatformGameEndedEvent published successfully");
    }

    private LobbyId resolveLobbyId(String gameId) {
        try {
            List<Lobby> lobbies = lobbyFacade.getLobbiesForGame(GameId.of(gameId), null);
            if (lobbies != null && !lobbies.isEmpty()) {
                log.debug("Found lobby by catalog gameId {}: {}", gameId, lobbies.get(0).getLobbyId());
                return lobbies.getFirst().getLobbyId();
            }
        } catch (Exception e) {
            log.debug("Error finding lobby by catalog gameId {}: {}", gameId, e.getMessage());
        }

        if (gameId.startsWith("lobby-")) {
            try {
                Lobby lobby = lobbyFacade.getLobbyById(LobbyId.of(gameId));
                if (lobby != null) {
                    log.debug("Found lobby by lobbyId {}", gameId);
                    return lobby.getLobbyId();
                }
            } catch (Exception e) {
                log.debug("Error finding lobby by lobbyId {}: {}", gameId, e.getMessage());
            }
        } else {
            String lobbyIdWithPrefix = "lobby-" + gameId;
            try {
                Lobby lobby = lobbyFacade.getLobbyById(LobbyId.of(lobbyIdWithPrefix));
                if (lobby != null) {
                    log.debug("Found lobby by adding lobby- prefix: {}", lobbyIdWithPrefix);
                    return lobby.getLobbyId();
                }
            } catch (Exception e) {
                log.debug("Error finding lobby with lobby- prefix {}: {}", lobbyIdWithPrefix, e.getMessage());
            }
        }

        return null;
    }
}
