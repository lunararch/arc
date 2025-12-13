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
        if (externalEvent == null || externalEvent.getGameId() == null) {
            log.warn("Received null or invalid GameEndedEvent, skipping translation");
            return;
        }

        LobbyId lobbyId = resolveLobbyId(GameId.of(externalEvent.getGameId()));

        if (lobbyId == null) {
            log.debug("Could not resolve lobbyId for external gameId {}, event will have null lobbyId",
                    externalEvent.getGameId());
        }

        PlatformGameEndedEvent platformEvent = new PlatformGameEndedEvent(
                this,
                GameId.of(externalEvent.getGameId()),
                lobbyId,
                externalEvent.getGameType(),
                externalEvent.getWinnerId(),
                externalEvent.getLoserId(),
                externalEvent.getResult(),
                externalEvent.getTimestamp()
        );

        log.debug("Translated external GameEndedEvent to PlatformGameEndedEvent: {}", platformEvent);
        eventPublisher.publishEvent(platformEvent);
    }

    private LobbyId resolveLobbyId(GameId externalGameId) {
        if (externalGameId.id().startsWith("lobby-")) {
            Lobby lobby = lobbyFacade.getLobbyById(LobbyId.of(externalGameId.id()));
            if (lobby != null) {
                return lobby.getLobbyId();
            }
        }

        Lobby lobby = lobbyFacade.getLobbyByExternalGameId(externalGameId);
        if (lobby != null) {
            return lobby.getLobbyId();
        }

        return null;
    }
}
