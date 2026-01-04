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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Lobby Management", description = "Endpoints for creating and managing game lobbies for multiplayer coordination")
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

    @Operation(
            summary = "Create a new game lobby",
            description = """
                    Creates a new lobby for a specific game. The authenticated user becomes the lobby host.
                    
                    **Lobby Lifecycle:**
                    1. Host creates lobby (WAITING status)
                    2. Players join the lobby
                    3. Players mark themselves as ready
                    4. Host starts the game (or auto-start after timeout)
                    5. Game ends and lobby is marked as COMPLETED
                    
                    **For External Games:**
                    External games should listen for lobby state changes via WebSocket or polling
                    to know when to start the actual game session.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Lobby created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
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

    @Operation(
            summary = "Join an existing lobby",
            description = "Allows the authenticated user to join an existing lobby that is in WAITING status."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully joined the lobby"),
            @ApiResponse(responseCode = "400", description = "Lobby is full or game has already started"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyDTO> joinLobby(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} joining lobby {}", currentUser.getId().id(), lobbyId);

        Lobby lobby = lobbyService.joinLobby(LobbyId.of(lobbyId), currentUser.getId());
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @Operation(
            summary = "Leave a lobby",
            description = """
                    Removes the authenticated user from the lobby. If the leaving user is the host
                    and other players remain, a new host is assigned. If the lobby becomes empty, it is deleted.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully left the lobby or lobby was deleted"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @PutMapping("/{lobbyId}/leave")
    public ResponseEntity<?> leaveLobby(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} leaving lobby {}", currentUser.getId().id(), lobbyId);

        Lobby lobby = lobbyService.leaveLobby(LobbyId.of(lobbyId), currentUser.getId());

        if (lobby == null) {
            return ResponseEntity.ok(Map.of("message", "Lobby deleted as it became empty"));
        }

        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @Operation(
            summary = "Set player ready status",
            description = """
                    Marks the authenticated user as ready or not ready in the lobby.
                    When all players are ready, a 60-second auto-start timer begins.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ready status updated"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @PostMapping("/{lobbyId}/ready")
    public ResponseEntity<LobbyDTO> setReady(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId,
            @Parameter(description = "Ready status (true/false)") @RequestParam(defaultValue = "true") boolean ready) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} setting ready={} in lobby {}", currentUser.getId().id(), ready, lobbyId);

        Lobby lobby = lobbyService.markPlayerReady(LobbyId.of(lobbyId), currentUser.getId(), ready);
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @Operation(
            summary = "Check auto-start status",
            description = """
                    Checks if the lobby should auto-start (all players ready for 60+ seconds).
                    Frontend should poll this endpoint to trigger auto-start.
                    """
    )
    @ApiResponse(responseCode = "200", description = "Auto-start check result")
    @PutMapping("/{lobbyId}/check-auto-start")
    public ResponseEntity<?> checkAutoStart(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {
        log.debug("Checking auto-start for lobby {}", lobbyId);

        Lobby lobby = lobbyService.checkAutoStart(LobbyId.of(lobbyId));

        if (lobby != null) {
            return ResponseEntity.ok(LobbyDTO.from(lobby));
        }

        return ResponseEntity.ok(Map.of("autoStarted", false));
    }

    @Operation(
            summary = "Start the game",
            description = """
                    Starts the game in the lobby. Only the host can start the game manually.
                    
                    **For External Games:**
                    When a lobby transitions to IN_GAME status, external games should:
                    1. Create a new game session with the lobby's participant IDs
                    2. Publish a GameStartedEvent via RabbitMQ
                    3. Begin the actual game logic
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game started successfully"),
            @ApiResponse(responseCode = "400", description = "Not enough players or not all ready"),
            @ApiResponse(responseCode = "403", description = "Only host can start the game"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @PutMapping("/{lobbyId}/start")
    public ResponseEntity<LobbyDTO> startGame(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {

        Profile currentUser = profileFacade.getCurrentProfile();
        log.info("User {} starting game in lobby {}", currentUser.getId().id(), lobbyId);

        Lobby lobby = lobbyService.startGame(LobbyId.of(lobbyId), currentUser.getId());
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @Operation(
            summary = "Complete/end the lobby",
            description = """
                    Marks the lobby as completed after the game ends.
                    
                    **For External Games:**
                    Call this endpoint when your game ends. Also publish a GameEndedEvent via RabbitMQ
                    with the winner and result information.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lobby completed"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @PutMapping("/{lobbyId}/complete")
    public ResponseEntity<LobbyDTO> completeLobby(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {
        log.info("Completing lobby {}", lobbyId);

        Lobby lobby = lobbyService.completeLobby(LobbyId.of(lobbyId));
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @Operation(
            summary = "Get lobbies for a game",
            description = "Returns all lobbies for a specific game, optionally filtered by status."
    )
    @ApiResponse(responseCode = "200", description = "List of lobbies")
    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<LobbyDTO>> getLobbiesForGame(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId,
            @Parameter(description = "Filter by lobby status (WAITING, IN_GAME, COMPLETED)") @RequestParam(required = false) LobbyStatus status) {

        log.debug("Fetching lobbies for game {} with status {}", gameId, status);

        List<LobbyDTO> lobbies = lobbyQueryService.getLobbiesForGame(GameId.of(gameId), status)
                .stream()
                .map(this::toLobbyDTO)
                .toList();

        return ResponseEntity.ok(lobbies);
    }

    @Operation(
            summary = "Get lobby details",
            description = "Returns detailed information about a specific lobby."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lobby found"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDTO> getLobby(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {
        log.debug("Fetching lobby {}", lobbyId);

        Lobby lobby = lobbyQueryService.getLobby(LobbyId.of(lobbyId));
        return ResponseEntity.ok(toLobbyDTO(lobby));
    }

    @Operation(
            summary = "Delete a lobby",
            description = "Deletes a lobby. Only the host can delete the lobby, and only while in WAITING status."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Lobby deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Only host can delete the lobby"),
            @ApiResponse(responseCode = "404", description = "Lobby not found")
    })
    @DeleteMapping("/{lobbyId}")
    public ResponseEntity<Void> deleteLobby(
            @Parameter(description = "The unique lobby identifier") @PathVariable String lobbyId) {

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
