package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.infrastructure.redis.GameCatalogMappingService;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.messaging.events.internal.PlatformGameEndedEvent;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
public class GameEndedLobbyListener {

    private static final Logger log = LoggerFactory.getLogger(GameEndedLobbyListener.class);

    private final LobbyFacade lobbyFacade;
    private final GameCatalogMappingService catalogMappingService;

    public GameEndedLobbyListener(LobbyFacade lobbyFacade,
                                  GameCatalogMappingService catalogMappingService) {
        this.lobbyFacade = lobbyFacade;
        this.catalogMappingService = catalogMappingService;
    }

    @EventListener
    public void onPlatformGameEnded(PlatformGameEndedEvent event) {
        LobbyId lobbyId = event.getLobbyId();

        if (lobbyId == null) {
            log.debug("No lobbyId available for external game {}, skipping lobby completion",
                    event.getExternalGameId());
            return;
        }

        completeLobby(lobbyId, event);
    }

    private void completeLobby(LobbyId lobbyId, PlatformGameEndedEvent event) {
        try {
            Lobby lobby = lobbyFacade.getLobbyById(lobbyId);
            if (lobby == null) {
                log.debug("Lobby {} not found, skipping completion", lobbyId);
                return;
            }

            ProfileId winnerId = ProfileId.of(event.getWinnerId());
            ProfileId loserId = ProfileId.of(event.getLoserId());
            GameId extGameId = event.getExternalGameId();

            lobbyFacade.completeLobby(lobbyId, winnerId, loserId);
            catalogMappingService.storeCatalogMapping(extGameId, lobby.getGameId());

            log.info("Lobby {} completed with gameId: {} - cached for rematch",
                    lobbyId, lobby.getGameId());
        } catch (IllegalStateException ise) {
            log.debug("Cannot complete lobby {} - {}", lobbyId, ise.getMessage());
        } catch (Exception e) {
            log.warn("Failed to complete lobby {}: {}", lobbyId, e.getMessage());
        }
    }
}
