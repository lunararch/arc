package be.kdg.ip3.arc.statistics.api;

import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.statistics.api.dto.*;
import be.kdg.ip3.arc.statistics.application.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private static final Logger log = LoggerFactory.getLogger(StatisticsController.class);

    private final StatisticsService statisticsService;
    private final ProfileService profileService;

    public StatisticsController(StatisticsService statisticsService, ProfileService profileService) {
        this.statisticsService = statisticsService;
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ResponseEntity<PlayerStatsDto> getMyStatistics() {
        log.info("Getting statistics for current user");
        PlayerStatsDto stats = statisticsService.getMyStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/profile/{profileId}")
    public ResponseEntity<PlayerStatsDto> getProfileStatistics(@PathVariable String profileId) {
        log.info("Getting statistics for profile: {}", profileId);
        PlayerStatsDto stats = statisticsService.getStatsForProfile(ProfileId.of(profileId));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/me/achievements")
    public ResponseEntity<List<GameAchievementsDto>> getMyAchievementsByGame() {
        log.info("Getting achievements by game for current user");
        var profile = profileService.getCurrentProfile();
        List<GameAchievementsDto> achievements = statisticsService.getAchievementsByGame(profile.getId());
        return ResponseEntity.ok(achievements);
    }

    @GetMapping("/profile/{profileId}/achievements")
    public ResponseEntity<List<GameAchievementsDto>> getProfileAchievementsByGame(@PathVariable String profileId) {
        log.info("Getting achievements by game for profile: {}", profileId);
        List<GameAchievementsDto> achievements = statisticsService.getAchievementsByGame(ProfileId.of(profileId));
        return ResponseEntity.ok(achievements);
    }

    @GetMapping("/me/achievements/all")
    public ResponseEntity<List<AchievementWithGameDto>> getAllMyAchievements() {
        log.info("Getting all achievements with game info for current user");
        var profile = profileService.getCurrentProfile();
        List<AchievementWithGameDto> achievements = statisticsService.getAllAchievementsWithGameInfo(profile.getId());
        return ResponseEntity.ok(achievements);
    }

    @GetMapping("/profile/{profileId}/achievements/all")
    public ResponseEntity<List<AchievementWithGameDto>> getAllProfileAchievements(@PathVariable String profileId) {
        log.info("Getting all achievements with game info for profile: {}", profileId);
        List<AchievementWithGameDto> achievements = statisticsService.getAllAchievementsWithGameInfo(ProfileId.of(profileId));
        return ResponseEntity.ok(achievements);
    }
}
