package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.infrastructure.redis.GameCatalogMappingService;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.messaging.events.GameEndedEvent;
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
        Lobby createdLobby = lobbyCreator.createRematchLobby(gameIdForLobby, GameId.of(event.getGameId()), playerIds);
        catalogMappingService.storeCatalogMapping(GameId.of(event.getGameId()), createdLobby.getGameId());
        log.info("Created lobby {} with gameId={}, stored mapping", createdLobby.getLobbyId().id(), createdLobby.getGameId());
    }

    public void processGameEnded(GameEndedEvent event) {
        if (event == null || event.getGameId() == null) {
            log.warn("Received null GameEndedEvent or gameId, skipping");
            return;
        }

        log.info("Processing GameEndedEvent for gameId={}, winner={}, loser={}",
                event.getGameId(), event.getWinnerId(), event.getLoserId());

        try {
            List<Lobby> lobbies = lobbyFacade.getLobbiesForGame(GameId.of(event.getGameId()), null);

            if (lobbies == null || lobbies.isEmpty()) {
                String lobbyPrefixedId = "lobby-" + event.getGameId();
                lobbies = lobbyFacade.getLobbiesForGame(GameId.of(lobbyPrefixedId), null);

                if (lobbies == null || lobbies.isEmpty()) {
                    try {
                        Lobby lobby = lobbyFacade.getLobbyById(LobbyId.of(lobbyPrefixedId));
                        if (lobby != null) {
                            lobbies = List.of(lobby);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }

            if (lobbies == null || lobbies.isEmpty()) {
                log.warn("No lobby found for gameId={} (tried with and without 'lobby-' prefix), cannot mark as completed", event.getGameId());
                return;
            }

            Lobby lobby = lobbies.getFirst();

            if (lobby.getStatus() != LobbyStatus.IN_PROGRESS) {
                log.info("Lobby {} is not IN_PROGRESS (status={}), skipping completion",
                        lobby.getLobbyId().id(), lobby.getStatus());
                return;
            }

            ProfileId winnerId = event.getWinnerId() != null && !event.getWinnerId().isBlank()
                    ? ProfileId.of(event.getWinnerId())
                    : null;
            ProfileId loserId = event.getLoserId() != null && !event.getLoserId().isBlank()
                    ? ProfileId.of(event.getLoserId())
                    : null;

            if (winnerId != null || loserId != null) {
                lobbyFacade.completeLobby(lobby.getLobbyId(), winnerId, loserId);
                log.info("Lobby {} completed with winner={}, loser={}",
                        lobby.getLobbyId().id(), winnerId, loserId);
            } else {
                lobbyFacade.completeLobby(lobby.getLobbyId());
                log.info("Lobby {} completed as draw", lobby.getLobbyId().id());
            }

            log.info("Lobby {} status updated to COMPLETED", lobby.getLobbyId().id());

        } catch (Exception ex) {
            log.error("Failed to process game ended for gameId={}: {}",
                    event.getGameId(), ex.getMessage(), ex);
        }
    }
}
