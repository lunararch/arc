package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.chat.application.ChatService;
import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import be.kdg.ip3.arc.lobby.infrastructure.redis.GameCatalogMappingService;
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
    private final GameCatalogMappingService catalogMappingService;
    private final ChatService chatService;

    public GameLobbyOrchestrator(LobbyService lobbyService,
                                 GameRegistrationResolver registrationResolver,
                                 LobbyCreator lobbyCreator,
                                 GameCatalogMappingService catalogMappingService,
                                 ChatService chatService) {
        this.lobbyService = lobbyService;
        this.registrationResolver = registrationResolver;
        this.lobbyCreator = lobbyCreator;
        this.catalogMappingService = catalogMappingService;
        this.chatService = chatService;
    }

    public void processGameStarted(GameStartedEvent event) {
        if (event == null || event.getGameId() == null) return;

        log.info("Processing GameStartedEvent for gameId={}, gameType={}, playerIds={}", 
                event.getGameId(), event.getGameType(), event.getPlayerIds());

        boolean isLobbyBased = event.getGameId().startsWith("lobby-");

        if (isLobbyBased) {
            Lobby existing = lobbyService.getLobbyById(event.getGameId());
            if (existing != null) {
                lobbyService.setExternalGameId(existing.getLobbyId().id(), event.getGameId());
                catalogMappingService.storeCatalogMapping(event.getGameId(), existing.getGameId());
                log.info("Stored catalog mapping: {} -> {}", event.getGameId(), existing.getGameId());
                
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
        if (found != null && !found.isEmpty()) {
            log.info("Lobby already exists for gameId={}, skipping creation", event.getGameId());
            return;
        }

        String gameIdForLobby = registrationResolver.resolve(event.getGameType());
        log.info("Resolver returned gameId={} for gameType={}", gameIdForLobby, event.getGameType());
        
        List<String> playerIds = event.getPlayerIds();
        if (playerIds != null && !playerIds.isEmpty()) {
            String cachedCatalogId = catalogMappingService.getCatalogGameId(event.getGameId());
            if (cachedCatalogId != null) {
                log.info("Found cached catalog ID for game {}: {}", event.getGameId(), cachedCatalogId);
                gameIdForLobby = cachedCatalogId;
            } else {
                Lobby recentLobby = lobbyService.findRecentCompletedLobbyByPlayers(playerIds);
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
        Lobby createdLobby = lobbyCreator.createRematchLobby(gameIdForLobby, event.getGameId(), event.getPlayerIds());
        catalogMappingService.storeCatalogMapping(event.getGameId(), createdLobby.getGameId());
        log.info("Created lobby {} with gameId={}, stored mapping", createdLobby.getLobbyId().id(), createdLobby.getGameId());
    }

    public void processGameEnded(GameEndedEvent event) {
        if (event == null || event.getGameId() == null) return;

        try {
            chatService.cleanupEmptyGameChatRoom(event.getGameId());
            log.debug("Attempted cleanup of empty chat room for game {}", event.getGameId());
        } catch (Exception e) {
            log.warn("Failed to cleanup chat room for game {}: {}", event.getGameId(), e.getMessage());
        }

        Lobby lobby = lobbyService.getLobbyByExternalGameId(event.getGameId());
        if (lobby != null) {
            try {
                chatService.cleanupEmptyGameChatRoom(lobby.getLobbyId().id());
                log.debug("Attempted cleanup of empty chat room for lobby {}", lobby.getLobbyId().id());
            } catch (Exception e) {
                log.warn("Failed to cleanup chat room for lobby {}: {}", lobby.getLobbyId().id(), e.getMessage());
            }
            
            try {
                lobbyService.completeLobby(lobby.getLobbyId().id(), event.getWinnerId(), event.getLoserId());
                log.info("Lobby {} completed with gameId: {} - cached for rematch", lobby.getLobbyId().id(), lobby.getGameId());
                catalogMappingService.storeCatalogMapping(event.getGameId(), lobby.getGameId());
            } catch (IllegalStateException ise) {
                log.debug("Cannot complete lobby {} - {}", lobby.getLobbyId().id(), ise.getMessage());
            }
            return;
        }

        if (event.getGameId().startsWith("lobby-")) {
            Lobby byId = lobbyService.getLobbyById(event.getGameId());
            if (byId != null) {
                try {
                    chatService.cleanupEmptyGameChatRoom(byId.getLobbyId().id());
                    log.debug("Attempted cleanup of empty chat room for lobby {}", byId.getLobbyId().id());
                } catch (Exception e) {
                    log.warn("Failed to cleanup chat room for lobby {}: {}", byId.getLobbyId().id(), e.getMessage());
                }
                
                try {
                    lobbyService.completeLobby(byId.getLobbyId().id(), event.getWinnerId(), event.getLoserId());
                    log.info("Lobby {} completed with gameId: {} - cached for rematch", byId.getLobbyId().id(), byId.getGameId());
                    catalogMappingService.storeCatalogMapping(event.getGameId(), byId.getGameId());
                } catch (IllegalStateException ise) {
                    log.debug("Cannot complete lobby {} - {}", byId.getLobbyId().id(), ise.getMessage());
                }
            }
        }
    }
}
