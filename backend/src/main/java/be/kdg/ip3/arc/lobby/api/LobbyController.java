package be.kdg.ip3.arc.lobby.api;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.api.dto.LobbyDTO;
import be.kdg.ip3.arc.lobby.application.LobbyQueryService;
import be.kdg.ip3.arc.lobby.application.LobbyService;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {

    private final LobbyService lobbyService;
    private final LobbyQueryService lobbyQueryService;
    private final ProfileFacade profileFacade;
    private static final Logger log = LoggerFactory.getLogger(LobbyController.class);

    public LobbyController(LobbyService lobbyService, LobbyQueryService lobbyQueryService, ProfileFacade profileFacade) {
        this.lobbyService = lobbyService;
        this.lobbyQueryService = lobbyQueryService;
        this.profileFacade = profileFacade;
    }

    @PostMapping
    public ResponseEntity<LobbyDTO> createLobby(
            @Valid @RequestBody CreateLobbyRequest request) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("Creating lobby for game {} by user {}", request.gameId(), currentUser.getId().id());

        Lobby lobby = lobbyService.createLobby(
                currentUser.getId(),
                GameId.of(request.gameId()),
                request.name(),
                request.minPlayers(),
                request.maxPlayers()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(LobbyDTO.from(lobby));
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyDTO> joinLobby(
            @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} joining lobby {}", currentUser.getId().id(), lobbyId);

        Lobby lobby = lobbyService.joinLobby(LobbyId.of(lobbyId), currentUser.getId());
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PutMapping("/{lobbyId}/leave")
    public ResponseEntity<?> leaveLobby(
            @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} leaving lobby {}", currentUser.getId().id(), lobbyId);

        Lobby lobby = lobbyService.leaveLobby(LobbyId.of(lobbyId), currentUser.getId());

        if (lobby == null) {
            return ResponseEntity.ok(Map.of("message", "Lobby deleted as it became empty"));
        }

        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PostMapping("/{lobbyId}/ready")
    public ResponseEntity<LobbyDTO> setReady(
            @PathVariable String lobbyId,
            @RequestParam(defaultValue = "true") boolean ready) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} setting ready={} in lobby {}", currentUser.getId().id(), ready, lobbyId);

        Lobby lobby = lobbyService.markPlayerReady(LobbyId.of(lobbyId), currentUser.getId(), ready);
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
            @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} starting game in lobby {}", currentUser.getId().id(), lobbyId);

        Lobby lobby = lobbyService.startGame(LobbyId.of(lobbyId), currentUser.getId());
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
            @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} deleting lobby {}", currentUser.getId().id(), lobbyId);

        lobbyService.deleteLobby(LobbyId.of(lobbyId), currentUser.getId());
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
