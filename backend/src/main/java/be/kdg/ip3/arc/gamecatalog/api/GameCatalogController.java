package be.kdg.ip3.arc.gamecatalog.api;

import be.kdg.ip3.arc.gamecatalog.api.dto.AchievementDefinitionDto;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameDTO;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationRequest;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationResponse;
import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameAlreadyExistsException;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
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
public class GameCatalogController {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogController.class);
    private final GameCatalogService gameCatalogService;
    private final LobbyFacade lobbyFacade;

    public GameCatalogController(GameCatalogService gameCatalogService, LobbyFacade lobbyFacade) {
        this.gameCatalogService = gameCatalogService;
        this.lobbyFacade = lobbyFacade;
    }

    @PostMapping("/register")
    public ResponseEntity<GameRegistrationResponse> registerGame(
            @Valid @RequestBody GameRegistrationRequest request) {
        try {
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
        } catch (GameAlreadyExistsException e) {
            log.warn("Game registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new GameRegistrationResponse(
                            null,
                            null,
                            "ERROR",
                            e.getMessage()
                    ));
        }
    }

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

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDTO> getGameById(@PathVariable String gameId) {
        try {
            Game game = gameCatalogService.getGameById(GameId.of(gameId));
            return ResponseEntity.ok(toDTO(game));
        } catch (GameNotFoundException e) {
            log.warn("Game not found: {}", gameId);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{gameId}/rules")
    public ResponseEntity<String> getRules(@PathVariable String gameId) {
        try {
            Game game = gameCatalogService.getGameById(GameId.of(gameId));
            String rules = game.getRules();
            if (rules == null) return ResponseEntity.notFound().build();
            return ResponseEntity.ok(rules);
        } catch (GameNotFoundException e) {
            log.warn("Game not found for rules: {}", gameId);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{gameId}/heartbeat")
    public ResponseEntity<Void> updateHeartbeat(@PathVariable String gameId) {
        try {
            gameCatalogService.updateHeartbeat(GameId.of(gameId));
            return ResponseEntity.ok().build();
        } catch (GameNotFoundException e) {
            log.warn("Game not found for heartbeat: {}", gameId);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{gameId}/deactivate")
    public ResponseEntity<Void> deactivateGame(@PathVariable String gameId) {
        try {
            gameCatalogService.deactivateGame(GameId.of(gameId));
            return ResponseEntity.ok().build();
        } catch (GameNotFoundException e) {
            log.warn("Game not found for deactivation: {}", gameId);
            return ResponseEntity.notFound().build();
        }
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

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        log.error("Error in game catalog controller", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An error occurred: " + e.getMessage());
    }
}
