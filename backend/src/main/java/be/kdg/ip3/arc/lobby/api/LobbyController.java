package be.kdg.ip3.arc.lobby.api;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.api.dto.LobbyDTO;
import be.kdg.ip3.arc.lobby.application.LobbyQueryService;
import be.kdg.ip3.arc.lobby.application.LobbyService;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {

    private final LobbyService lobbyService;
    private final LobbyQueryService lobbyQueryService;
    private static final Logger log = LoggerFactory.getLogger(LobbyController.class);

    public LobbyController(LobbyService lobbyService, LobbyQueryService lobbyQueryService) {
        this.lobbyService = lobbyService;
        this.lobbyQueryService = lobbyQueryService;
    }

    @PostMapping
    public ResponseEntity<LobbyDTO> createLobby(
            @Valid @RequestBody CreateLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString("sub");
        log.info("Creating lobby for game {} by user {}", request.gameId(), userId);

        Lobby lobby = lobbyService.createLobby(
                ProfileId.of(userId),
                GameId.of(request.gameId()),
                request.name(),
                request.minPlayers(),
                request.maxPlayers()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(LobbyDTO.from(lobby));
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyDTO> joinLobby(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString("sub");
        log.info("User {} joining lobby {}", userId, lobbyId);

        Lobby lobby = lobbyService.joinLobby(LobbyId.of(lobbyId), ProfileId.of(userId));
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PutMapping("/{lobbyId}/leave")
    public ResponseEntity<?> leaveLobby(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString("sub");
        log.info("User {} leaving lobby {}", userId, lobbyId);

        Lobby lobby = lobbyService.leaveLobby(LobbyId.of(lobbyId), ProfileId.of(userId));

        if (lobby == null) {
            return ResponseEntity.ok(Map.of("message", "Lobby deleted as it became empty"));
        }

        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PostMapping("/{lobbyId}/ready")
    public ResponseEntity<LobbyDTO> setReady(
            @PathVariable String lobbyId,
            @RequestParam(defaultValue = "true") boolean ready,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString("sub");
        log.info("User {} setting ready={} in lobby {}", userId, ready, lobbyId);

        Lobby lobby = lobbyService.markPlayerReady(LobbyId.of(lobbyId), ProfileId.of(userId), ready);
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PutMapping("/{lobbyId}/check-auto-start")
    public ResponseEntity<?> checkAutoStart(@PathVariable String lobbyId) {
        log.debug("Checking auto-start for lobby {}", lobbyId);

        Lobby lobby = lobbyService.checkAutoStart(LobbyId.of(lobbyId));

        if (lobby != null) {
            return ResponseEntity.ok(LobbyDTO.from(lobby));
        }

        return ResponseEntity.ok(Map.of("autoStarted", false));
    }

    @PutMapping("/{lobbyId}/start")
    public ResponseEntity<LobbyDTO> startGame(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString("sub");
        log.info("User {} starting game in lobby {}", userId, lobbyId);

        Lobby lobby = lobbyService.startGame(LobbyId.of(lobbyId), ProfileId.of(userId));
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PutMapping("/{lobbyId}/complete")
    public ResponseEntity<LobbyDTO> completeLobby(@PathVariable String lobbyId) {
        log.info("Completing lobby {}", lobbyId);

        Lobby lobby = lobbyService.completeLobby(LobbyId.of(lobbyId));
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<LobbyDTO>> getLobbiesForGame(
            @PathVariable String gameId,
            @RequestParam(required = false) LobbyStatus status) {

        log.debug("Fetching lobbies for game {} with status {}", gameId, status);

        List<LobbyDTO> lobbies = lobbyQueryService.getLobbiesForGame(GameId.of(gameId), status)
                .stream()
                .map(this::toLobbyDTO)
                .toList();

        return ResponseEntity.ok(lobbies);
    }

    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDTO> getLobby(@PathVariable String lobbyId) {
        log.debug("Fetching lobby {}", lobbyId);

        Lobby lobby = lobbyQueryService.getLobby(LobbyId.of(lobbyId));
        return ResponseEntity.ok(toLobbyDTO(lobby));
    }

    @DeleteMapping("/{lobbyId}")
    public ResponseEntity<Void> deleteLobby(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString("sub");
        log.info("User {} deleting lobby {}", userId, lobbyId);

        lobbyService.deleteLobby(LobbyId.of(lobbyId), ProfileId.of(userId));
        return ResponseEntity.noContent().build();
    }

    private LobbyDTO toLobbyDTO(Lobby lobby) {
        LobbyDTO dto = LobbyDTO.from(lobby);

        if (lobby.getWinnerId() == null && lobby.getLoserId() == null) {
            return dto;
        }

        var playerNames = lobbyQueryService.getPlayerNames(lobby);
        return dto.withPlayerNames(
                playerNames.get("winnerName"),
                playerNames.get("loserName")
        );
    }
}
