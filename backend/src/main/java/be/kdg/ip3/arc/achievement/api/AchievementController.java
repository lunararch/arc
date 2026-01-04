package be.kdg.ip3.arc.achievement.api;

import be.kdg.ip3.arc.achievement.api.dto.AchievementDto;
import be.kdg.ip3.arc.achievement.api.dto.AvailableAchievementDto;
import be.kdg.ip3.arc.achievement.api.dto.UnlockAchievementRequest;
import be.kdg.ip3.arc.achievement.application.AchievementService;
import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/achievements")
@Tag(name = "Achievements", description = "Endpoints for managing player achievements")
public class AchievementController {

    private static final Logger log = LoggerFactory.getLogger(AchievementController.class);

    private final AchievementService achievementService;
    private final ProfileService profileService;
    private final GameCatalogService gameCatalogService;

    public AchievementController(AchievementService achievementService, ProfileService profileService, 
                                 GameCatalogService gameCatalogService) {
        this.achievementService = achievementService;
        this.profileService = profileService;
        this.gameCatalogService = gameCatalogService;
    }

    @Operation(
            summary = "Get current user's achievements",
            description = "Returns all achievements unlocked by the currently authenticated user."
    )
    @ApiResponse(responseCode = "200", description = "List of unlocked achievements")
    @GetMapping("/me")
    public ResponseEntity<List<AchievementDto>> getMyAchievements() {
        var profile = profileService.getCurrentProfile();
        var achievements = achievementService.getAchievementsForProfile(profile.getId());
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @Operation(
            summary = "Get current user's achievements for a specific game",
            description = "Returns achievements unlocked by the current user for a specific game."
    )
    @ApiResponse(responseCode = "200", description = "List of unlocked achievements for the game")
    @GetMapping("/me/game/{gameId}")
    public ResponseEntity<List<AchievementDto>> getMyAchievementsForGame(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        var profile = profileService.getCurrentProfile();
        var achievements = achievementService.getAchievementsForProfileAndGame(
                profile.getId(),
                GameId.of(gameId)
        );
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @Operation(
            summary = "Get achievements for a specific profile",
            description = "Returns all achievements unlocked by a specific user profile."
    )
    @ApiResponse(responseCode = "200", description = "List of unlocked achievements")
    @GetMapping("/profile/{profileId}")
    public ResponseEntity<List<AchievementDto>> getAchievementsForProfile(
            @Parameter(description = "The unique profile identifier") @PathVariable String profileId) {
        var achievements = achievementService.getAchievementsForProfile(ProfileId.of(profileId));
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @Operation(
            summary = "Get achievements for a profile and game",
            description = "Returns achievements unlocked by a specific user for a specific game."
    )
    @ApiResponse(responseCode = "200", description = "List of unlocked achievements")
    @GetMapping("/profile/{profileId}/game/{gameId}")
    public ResponseEntity<List<AchievementDto>> getAchievementsForProfileAndGame(
            @Parameter(description = "The unique profile identifier") @PathVariable String profileId,
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        var achievements = achievementService.getAchievementsForProfileAndGame(
                ProfileId.of(profileId),
                GameId.of(gameId)
        );
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @Operation(
            summary = "Get unlocked and available achievements for a game",
            description = """
                    Returns both the achievements unlocked by the current user and all available achievements
                    for a specific game. Useful for displaying achievement progress.
                    """
    )
    @ApiResponse(responseCode = "200", description = "Unlocked and available achievements")
    @GetMapping("/me/game/{gameId}/with-available")
    public ResponseEntity<Map<String, Object>> getMyAchievementsWithAvailable(
            @Parameter(description = "The unique game identifier") @PathVariable String gameId) {
        var profile = profileService.getCurrentProfile();
        var unlockedAchievements = achievementService.getAchievementsForProfileAndGame(
                profile.getId(),
                GameId.of(gameId)
        );
        var unlockedDtos = unlockedAchievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        
        List<AvailableAchievementDto> availableAchievements = List.of();
        try {
            Game game = gameCatalogService.getGameById(GameId.of(gameId));
            availableAchievements = game.getAchievementDefinitions().stream()
                    .map(def -> new AvailableAchievementDto(def.getCode(), def.getName(), def.getDescription()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Could not fetch available achievements for game {}: {}", gameId, e.getMessage());
        }
        
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("unlocked", unlockedDtos);
        response.put("available", availableAchievements);
        
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Unlock an achievement for a player",
            description = """
                    Unlocks a specific achievement for a player. This is the REST API alternative to 
                    publishing AchievementAcquiredEvent via RabbitMQ.
                    
                    **For External Games:**
                    When a player earns an achievement in your game:
                    1. Use this REST endpoint, OR
                    2. Publish an AchievementAcquiredEvent to RabbitMQ
                    
                    The achievementId must match one of the codes defined in your game's achievements list
                    during registration.
                    
                    **Important:** If the achievement is already unlocked, no error is returned.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Achievement unlocked successfully (or already unlocked)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AchievementDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "id": "123e4567-e89b-12d3-a456-426614174000",
                                        "code": "FIRST_WIN",
                                        "name": "First Victory",
                                        "description": "Win your first game",
                                        "gameId": "550e8400-e29b-41d4-a716-446655440000",
                                        "unlockedAt": "2026-01-04T15:30:00"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Player or game not found")
    })
    @PostMapping("/unlock")
    public ResponseEntity<AchievementDto> unlockAchievement(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Achievement unlock request",
                    content = @Content(
                            examples = @ExampleObject(value = """
                                    {
                                        "playerId": "user-uuid-here",
                                        "gameId": "game-uuid-here",
                                        "achievementId": "FIRST_WIN"
                                    }
                                    """)
                    )
            )
            @RequestBody UnlockAchievementRequest request) {
        log.info("Received achievement unlock request: player={}, achievement={}, game={}",
                request.playerId(), request.achievementId(), request.gameId());

        Achievement achievement = achievementService.unlockAchievement(
                ProfileId.of(request.playerId()),
                GameId.of(request.gameId()),
                request.achievementId(),
                null
        );

        if (achievement == null) {
            log.debug("Achievement {} already unlocked for player {}", request.achievementId(), request.playerId());
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.ok(AchievementDto.from(achievement));
    }
}
