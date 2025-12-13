package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.infrastructure.redis.GameCatalogMappingService;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.messaging.events.GameStartedEvent;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameLobbyOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(GameLobbyOrchestrator.class);

    private final LobbyFacade lobbyFacade;
    private final GameRegistrationResolver registrationResolver;
    private final LobbyCreator lobbyCreator;
    private final GameCatalogMappingService catalogMappingService;

    public GameLobbyOrchestrator(LobbyFacade lobbyFacade,
                                 GameRegistrationResolver registrationResolver,
                                 LobbyCreator lobbyCreator,
                                 GameCatalogMappingService catalogMappingService) {
        this.lobbyFacade = lobbyFacade;
        this.registrationResolver = registrationResolver;
        this.lobbyCreator = lobbyCreator;
        this.catalogMappingService = catalogMappingService;
    }

    public void processGameStarted(GameStartedEvent event) {
        if (event == null || event.getGameId() == null) return;

        log.info("Processing GameStartedEvent for gameId={}, gameType={}, playerIds={}", 
                event.getGameId(), event.getGameType(), event.getPlayerIds());

        boolean isLobbyBased = event.getGameId().startsWith("lobby-");

        if (isLobbyBased) {
            Lobby existing = lobbyFacade.getLobbyById(LobbyId.of(event.getGameId()));
            if (existing != null) {
                lobbyFacade.updateExternalGameId(existing.getLobbyId(), GameId.of(event.getGameId()));
                catalogMappingService.storeCatalogMapping(GameId.of(event.getGameId()), existing.getGameId());
                log.info("Stored catalog mapping: {} -> {}", event.getGameId(), existing.getGameId());
                
                if (existing.getStatus() != LobbyStatus.IN_PROGRESS) {
                    try {
                        lobbyFacade.getLobby(existing.getLobbyId());
                    } catch (Exception ignored) {
                    }
                }
                return;
            }
        }

        List<Lobby> found = lobbyFacade.getLobbiesForGame(GameId.of(event.getGameId()), null);
        if (found != null && !found.isEmpty()) {
            log.info("Lobby already exists for gameId={}, skipping creation", event.getGameId());
            return;
        }

        GameId gameIdForLobby = GameId.of(registrationResolver.resolve(event.getGameType()));
        log.info("Resolver returned gameId={} for gameType={}", gameIdForLobby, event.getGameType());

        List<ProfileId> playerIds = event.getPlayerIds().stream().map(ProfileId::of).toList();
        if (playerIds != null && !playerIds.isEmpty()) {
            GameId cachedCatalogId = GameId.of(catalogMappingService.getCatalogGameId(event.getGameId()));
            if (cachedCatalogId != null) {
                log.info("Found cached catalog ID for game {}: {}", event.getGameId(), cachedCatalogId);
                gameIdForLobby = cachedCatalogId;
            } else {
                Lobby recentLobby = lobbyFacade.findRecentCompletedLobbyByPlayers(playerIds);
                if (recentLobby != null) {
                    log.info("Found recent completed lobby {} for rematch, using gameId: {}", 
                            recentLobby.getLobbyId().id(), recentLobby.getGameId());
                    gameIdForLobby = recentLobby.getGameId();
                } else {
                    log.warn("No parent lobby found for players {}, using resolver result: {}", 
                            playerIds, gameIdForLobby);
                }
            }
        }

        log.info("Creating rematch lobby with catalog gameId={} for external game={}", gameIdForLobby, event.getGameId());
        Lobby createdLobby = lobbyCreator.createRematchLobby(gameIdForLobby, event.getGameId(), playerIds);
        catalogMappingService.storeCatalogMapping(GameId.of(event.getGameId()), createdLobby.getGameId());
        log.info("Created lobby {} with gameId={}, stored mapping", createdLobby.getLobbyId().id(), createdLobby.getGameId());
    }
}
