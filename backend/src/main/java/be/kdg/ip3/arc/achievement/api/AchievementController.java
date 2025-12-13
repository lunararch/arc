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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/achievements")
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

    @GetMapping("/me")
    public ResponseEntity<List<AchievementDto>> getMyAchievements() {
        var profile = profileService.getCurrentProfile();
        var achievements = achievementService.getAchievementsForProfile(profile.getId());
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/me/game/{gameId}")
    public ResponseEntity<List<AchievementDto>> getMyAchievementsForGame(@PathVariable String gameId) {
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

    @GetMapping("/profile/{profileId}")
    public ResponseEntity<List<AchievementDto>> getAchievementsForProfile(@PathVariable String profileId) {
        var achievements = achievementService.getAchievementsForProfile(ProfileId.of(profileId));
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/profile/{profileId}/game/{gameId}")
    public ResponseEntity<List<AchievementDto>> getAchievementsForProfileAndGame(
            @PathVariable String profileId,
            @PathVariable String gameId) {
        var achievements = achievementService.getAchievementsForProfileAndGame(
                ProfileId.of(profileId),
                GameId.of(gameId)
        );
        var dtos = achievements.stream()
                .map(AchievementDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/me/game/{gameId}/with-available")
    public ResponseEntity<Map<String, Object>> getMyAchievementsWithAvailable(@PathVariable String gameId) {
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

    @PostMapping("/unlock")
    public ResponseEntity<AchievementDto> unlockAchievement(@RequestBody UnlockAchievementRequest request) {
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
