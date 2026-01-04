package be.kdg.ip3.arc.gamecatalog.api;

import be.kdg.ip3.arc.gamecatalog.api.dto.AchievementDefinitionDto;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameDTO;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationRequest;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationResponse;
import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/games")
@Tag(name = "Game Registration", description = "Endpoints for registering and managing external games on the ARC platform")
public class GameCatalogController {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogController.class);
    private final GameCatalogService gameCatalogService;
    private final LobbyFacade lobbyFacade;

    public GameCatalogController(GameCatalogService gameCatalogService, LobbyFacade lobbyFacade) {
        this.gameCatalogService = gameCatalogService;
        this.lobbyFacade = lobbyFacade;
    }

    @Operation(
            summary = "Register a new game",
            description = """
                    Registers a new external game with the ARC platform. This endpoint is the REST API alternative 
                    to RabbitMQ-based registration. Use this when you prefer direct HTTP communication over messaging.
                    
                    **Required fields:**
                    - `name`: Unique game name
                    - `description`: Game description shown in the catalog
                    - `version`: Current version of your game
                    - `gameUrl`: URL where your game frontend is hosted
                    
                    **Optional fields:**
                    - `iconUrl`: URL to game icon/logo
                    - `achievements`: List of available achievements
                    - `price`: Price in specified currency (0 for free games)
                    - `rules`: Game rules in Markdown format
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Game successfully registered",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = GameRegistrationResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "gameId": "550e8400-e29b-41d4-a716-446655440000",
                                        "name": "My Board Game",
                                        "status": "REGISTERED",
                                        "message": "Game successfully registered"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request - missing required fields"),
            @ApiResponse(responseCode = "409", description = "Game with this name already exists")
    })
    @PostMapping("/register")
    public ResponseEntity<GameRegistrationResponse> registerGame(
            @Valid @RequestBody GameRegistrationRequest request) {
        log.info("Received game registration request for: {}", request.getName());

        var achievementDefinitions = request.getAchievements() != null
                ? request.getAchievements().stream()
                .map(AchievementDefinitionDto::toDomain)
                .toList()
                : null;

        Game game = gameCatalogService.registerGame(
                request.getName(),
                request.getDescription(),
                request.getVersion(),
                request.getIconUrl(),
                request.getGameUrl(),
                achievementDefinitions,
                request.getPrice(),
                request.getCurrency(),
                request.getRules()
        );

        GameRegistrationResponse response = new GameRegistrationResponse(
                game.getGameId().toString(),
                game.getName(),
                "REGISTERED",
                "Game successfully registered"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Get all registered games",
            description = "Returns a list of all games registered with the platform, including inactive games."
    )
    @ApiResponse(responseCode = "200", description = "List of all games")
    @Tag(name = "Game Catalog")
    @GetMapping
    public ResponseEntity<List<GameDTO>> getAllGames(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        List<Game> games = gameCatalogService.getAllGames(search, sortBy, sortOrder);
        List<GameDTO> gameDTOs = games.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(gameDTOs);
    }

    @Operation(
            summary = "Get all active/online games",
            description = """
                    Returns only games that are currently marked as online (receiving heartbeats).
                    This is the primary endpoint for the game catalog display.
                    """
    )
    @ApiResponse(responseCode = "200", description = "List of active games")
    @Tag(name = "Game Catalog")
    @GetMapping("/active")
    public ResponseEntity<List<GameDTO>> getActiveGames(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        List<Game> games = gameCatalogService.getActiveGames(search, sortBy, sortOrder);
        List<GameDTO> gameDTOs = games.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(gameDTOs);
    }

    @Operation(
            summary = "Get game by ID",
            description = "Returns detailed information about a specific registered game."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game found"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @Tag(name = "Game Catalog")
    @GetMapping("/{gameId}")
    public ResponseEntity<GameDTO> getGameById(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        Game game = gameCatalogService.getGameById(GameId.of(gameId));
        return ResponseEntity.ok(toDTO(game));
    }

    @Operation(
            summary = "Get game rules",
            description = "Returns the game rules in Markdown format."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rules found", content = @Content(mediaType = "text/plain")),
            @ApiResponse(responseCode = "404", description = "Game or rules not found")
    })
    @Tag(name = "Game Catalog")
    @GetMapping("/{gameId}/rules")
    public ResponseEntity<String> getRules(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        Game game = gameCatalogService.getGameById(GameId.of(gameId));
        String rules = game.getRules();
        if (rules == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rules);
    }

    @Operation(
            summary = "Send game heartbeat",
            description = """
                    Updates the last heartbeat timestamp for a game to keep it marked as online.
                    
                    **Important for External Games:**
                    - Call this endpoint every 30 seconds to maintain online status
                    - Games without heartbeats for 2+ minutes are marked as offline
                    - Offline games are hidden from the active games list
                    
                    This should be called from your game backend, not from the frontend.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Heartbeat received successfully"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @Tag(name = "Game Health")
    @PostMapping("/{gameId}/heartbeat")
    public ResponseEntity<Void> updateHeartbeat(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        gameCatalogService.updateHeartbeat(GameId.of(gameId));
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Deactivate a game",
            description = """
                    Manually deactivates a game, removing it from the active games list.
                    Use this when your game is going offline for maintenance.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game deactivated successfully"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @Tag(name = "Game Health")
    @PostMapping("/{gameId}/deactivate")
    public ResponseEntity<Void> deactivateGame(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        gameCatalogService.deactivateGame(GameId.of(gameId));
        return ResponseEntity.ok().build();
    }

    private GameDTO toDTO(Game game) {
        var achievementDtos = game.getAchievementDefinitions().stream()
                .map(AchievementDefinitionDto::from)
                .toList();

        int currentPlayersCount = 0;
        if (game.isOnline()) {
            currentPlayersCount = lobbyFacade.countPlayersInGame(game.getGameId());
        }

        return new GameDTO(
                game.getGameId().toString(),
                game.getName(),
                game.getDescription(),
                game.getVersion(),
                game.getIconUrl(),
                game.getGameUrl(),
                game.getStatus().name(),
                game.getRegisteredAt().dateTime(),
                game.getLastHeartbeat().dateTime(),
                game.isOnline(),
                achievementDtos,
                currentPlayersCount,
                game.getPrice(),
                game.getCurrency(),
                game.getRules()
        );
    }
}
