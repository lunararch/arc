package be.kdg.ip3.arc.lobby.api;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/game-instances")
public class GameInstanceController {
    private static final Logger logger = LoggerFactory.getLogger(GameInstanceController.class);

    private final LobbyFacade lobbyFacade;

    public GameInstanceController(LobbyFacade lobbyFacade) {
        this.lobbyFacade = lobbyFacade;
    }

    @PostMapping
    public ResponseEntity<Void> reportGameStarted(@RequestBody Map<String, String> request) {
        GameId gameInstanceId = GameId.of(request.get("gameInstanceId"));
        String gameId = request.get("gameId");

        logger.info("Received game started report: instanceId={}, gameId={}", gameInstanceId, gameId);

        try {
            Lobby lobby = findLobbyByGameInstanceId(gameInstanceId);

            if (lobby != null) {
                logger.info("✅ Found lobby {} for game instance {}, already started",
                        lobby.getLobbyId().id(), gameInstanceId);
            } else {
                logger.info("No lobby found for game instance {}, assuming standalone game", gameInstanceId);
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Failed to process game started report: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{gameInstanceId}")
    public ResponseEntity<Void> reportGameEnded(
            @PathVariable String gameInstanceId,
            @RequestBody Map<String, String> request) {

        String winnerId = request.get("winnerId");
        String loserId = request.get("loserId");
        String endReason = request.get("endReason");

        logger.info("Received game ended report: instanceId={}, winner={}, loser={}, reason={}",
                gameInstanceId, winnerId, loserId, endReason);

        try {
            Lobby lobby = findLobbyByGameInstanceId(GameId.of(gameInstanceId));

            if (lobby == null) {
                logger.warn("No lobby found for game instance {}, cannot complete", gameInstanceId);
                return ResponseEntity.ok().build();
            }

            boolean winnerIsAI = winnerId != null && winnerId.toUpperCase().contains("AI");
            boolean loserIsAI = loserId != null && loserId.toUpperCase().contains("AI");

            if (winnerId != null && !winnerId.isBlank() && loserId != null && !loserId.isBlank()
                    && !winnerIsAI && !loserIsAI) {
                lobbyFacade.completeLobby(lobby.getLobbyId(), ProfileId.of(winnerId), ProfileId.of(loserId));
                logger.info("✅ Completed lobby {} with winner={}, loser={}",
                        lobby.getLobbyId().id(), winnerId, loserId);
            } else {
                lobbyFacade.completeLobby(lobby.getLobbyId());
                if (winnerIsAI || loserIsAI) {
                    logger.info("✅ Completed lobby {} (AI player involved: winner={}, loser={})",
                            lobby.getLobbyId().id(), winnerId, loserId);
                } else {
                    logger.info("✅ Completed lobby {} (draw/no winner)", lobby.getLobbyId().id());
                }
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Failed to process game ended report: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{gameInstanceId}")
    public ResponseEntity<Map<String, Object>> getGameInstance(@PathVariable String gameInstanceId) {
        logger.info("Getting game instance: {}", gameInstanceId);

        try {
            Lobby lobby = findLobbyByGameInstanceId(GameId.of(gameInstanceId));

            if (lobby == null) {
                return ResponseEntity.notFound().build();
            }

            Map<String, Object> response = Map.of(
                    "gameInstanceId", gameInstanceId,
                    "lobbyId", lobby.getLobbyId().id(),
                    "status", lobby.getStatus().toString(),
                    "startedAt", lobby.getStartedAt() != null ? lobby.getStartedAt().toString() : "",
                    "endedAt", lobby.getEndedAt() != null ? lobby.getEndedAt().toString() : ""
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get game instance: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    private Lobby findLobbyByGameInstanceId(GameId gameInstanceId) {
        if (gameInstanceId != null && gameInstanceId.id().startsWith("lobby-")) {
            try {
                Lobby lobby = lobbyFacade.getLobbyById(LobbyId.of(gameInstanceId.id()));
                if (lobby != null) {
                    logger.debug("Found lobby by direct ID lookup: {}", gameInstanceId);
                    return lobby;
                }
            } catch (Exception e) {
                logger.debug("No lobby found by ID {}, trying externalGameId lookup", gameInstanceId);
            }
        }

        try {
            Lobby lobby = lobbyFacade.getLobbyByExternalGameId(gameInstanceId);
            if (lobby != null) {
                logger.debug("Found lobby by externalGameId: {}", gameInstanceId);
                return lobby;
            }
        } catch (Exception e) {
            logger.debug("No lobby found by externalGameId: {}", gameInstanceId);
        }

        return null;
    }
}
