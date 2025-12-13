package be.kdg.ip3.arc.statistics.application;

import be.kdg.ip3.arc.achievement.application.AchievementService;
import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyRepository;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.statistics.api.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsService.class);

    private final LobbyRepository lobbyRepository;
    private final AchievementService achievementService;
    private final GameCatalogService gameCatalogService;
    private final ProfileService profileService;

    public StatisticsService(LobbyRepository lobbyRepository,
                              AchievementService achievementService,
                              GameCatalogService gameCatalogService,
                              ProfileService profileService) {
        this.lobbyRepository = lobbyRepository;
        this.achievementService = achievementService;
        this.gameCatalogService = gameCatalogService;
        this.profileService = profileService;
    }

    public PlayerStatsDto getMyStats() {
        Profile profile = profileService.getCurrentProfile();
        return getStatsForProfile(profile.getId());
    }

    public PlayerStatsDto getStatsForProfile(ProfileId profileId) {
        Profile profile = profileService.getProfileById(profileId);

        long totalWins = lobbyRepository.countWinsByProfileId(profileId);
        long totalLosses = lobbyRepository.countLossesByProfileId(profileId);
        long totalDraws = lobbyRepository.countDrawsByProfileId(profileId);

        List<Achievement> achievements = achievementService.getAchievementsForProfile(profileId);
        int totalAchievements = achievements.size();

        List<GameId> gameIds = lobbyRepository.findDistinctGameIdsByProfileId(profileId);
        int gamesWithActivity = gameIds.size();

        List<GameStatsDto> gameStats = new ArrayList<>();
        for (GameId gameId : gameIds) {
            GameStatsDto gameStat = getGameStatsForProfile(profileId, gameId);
            if (gameStat != null) {
                gameStats.add(gameStat);
            }
        }

        gameStats.sort((a, b) -> Integer.compare(b.totalGamesPlayed(), a.totalGamesPlayed()));

        return PlayerStatsDto.of(
                profileId.id(),
                profile.getUsername(),
                profile.getDisplayName() != null ? profile.getDisplayName() : profile.getUsername(),
                profile.getAvatarUrl(),
                (int) totalWins,
                (int) totalLosses,
                (int) totalDraws,
                totalAchievements,
                gamesWithActivity,
                gameStats
        );
    }

    public GameStatsDto getGameStatsForProfile(ProfileId profileId, GameId gameId) {
        try {
            Game game = gameCatalogService.getGameById(gameId);

            long wins = lobbyRepository.countWinsByProfileIdAndGameId(profileId, gameId);
            long losses = lobbyRepository.countLossesByProfileIdAndGameId(profileId, gameId);
            long draws = lobbyRepository.countDrawsByProfileIdAndGameId(profileId, gameId);

            List<Achievement> unlockedAchievements = achievementService.getAchievementsForProfileAndGame(profileId, gameId);
            int totalAchievementsAvailable = game.getAchievementDefinitions() != null 
                    ? game.getAchievementDefinitions().size() 
                    : 0;

            return GameStatsDto.of(
                    gameId.id(),
                    game.getName(),
                    game.getIconUrl(),
                    (int) wins,
                    (int) losses,
                    (int) draws,
                    unlockedAchievements.size(),
                    totalAchievementsAvailable
            );
        } catch (Exception e) {
            log.warn("Could not get game stats for game {}: {}", gameId, e.getMessage());
            return null;
        }
    }

    public List<GameAchievementsDto> getAchievementsByGame(ProfileId profileId) {
        List<Achievement> unlockedAchievements = achievementService.getAchievementsForProfile(profileId);
        
        Map<GameId, List<Achievement>> achievementsByGame = unlockedAchievements.stream()
                .collect(Collectors.groupingBy(Achievement::getGameId));

        List<GameId> gameIds = lobbyRepository.findDistinctGameIdsByProfileId(profileId);
        
        Set<GameId> allGameIds = new HashSet<>(gameIds);
        allGameIds.addAll(achievementsByGame.keySet());

        List<GameAchievementsDto> result = new ArrayList<>();

        for (GameId gameId : allGameIds) {
            try {
                Game game = gameCatalogService.getGameById(gameId);
                List<AchievementDefinition> allDefs = game.getAchievementDefinitions();
                if (allDefs == null) allDefs = new ArrayList<>();

                List<Achievement> unlocked = achievementsByGame.getOrDefault(gameId, new ArrayList<>());
                Set<String> unlockedCodes = unlocked.stream()
                        .map(Achievement::getAchievementCode)
                        .collect(Collectors.toSet());

                Map<String, Achievement> unlockedByCode = unlocked.stream()
                        .collect(Collectors.toMap(Achievement::getAchievementCode, a -> a, (a1, a2) -> a1));

                List<AchievementDetailDto> achievementDetails = new ArrayList<>();

                for (AchievementDefinition def : allDefs) {
                    if (unlockedCodes.contains(def.getCode())) {
                        Achievement a = unlockedByCode.get(def.getCode());
                        achievementDetails.add(AchievementDetailDto.unlocked(
                                def.getCode(),
                                def.getName(),
                                def.getDescription(),
                                a.getUnlockedAt().dateTime()
                        ));
                    } else {
                        achievementDetails.add(AchievementDetailDto.locked(
                                def.getCode(),
                                def.getName(),
                                def.getDescription()
                        ));
                    }
                }

                achievementDetails.sort((a, b) -> {
                    if (a.unlocked() && !b.unlocked()) return -1;
                    if (!a.unlocked() && b.unlocked()) return 1;
                    if (a.unlocked() && b.unlocked()) {
                        return b.unlockedAt().compareTo(a.unlockedAt());
                    }
                    return a.name().compareTo(b.name());
                });

                result.add(GameAchievementsDto.of(
                        gameId.id(),
                        game.getName(),
                        game.getIconUrl(),
                        achievementDetails,
                        allDefs.size()
                ));
            } catch (Exception e) {
                log.warn("Could not process game {} for achievements: {}", gameId, e.getMessage());
            }
        }

        result.sort((a, b) -> {
            int cmp = Double.compare(b.progressPercent(), a.progressPercent());
            if (cmp == 0) cmp = Integer.compare(b.unlockedCount(), a.unlockedCount());
            return cmp;
        });

        return result;
    }

    public List<AchievementWithGameDto> getAllAchievementsWithGameInfo(ProfileId profileId) {
        List<Achievement> achievements = achievementService.getAchievementsForProfile(profileId);
        List<AchievementWithGameDto> result = new ArrayList<>();

        Map<GameId, List<Achievement>> byGame = achievements.stream()
                .collect(Collectors.groupingBy(Achievement::getGameId));

        for (Map.Entry<GameId, List<Achievement>> entry : byGame.entrySet()) {
            GameId gameId = entry.getKey();
            try {
                Game game = gameCatalogService.getGameById(gameId);
                Map<String, AchievementDefinition> defsByCode = new HashMap<>();
                if (game.getAchievementDefinitions() != null) {
                    for (AchievementDefinition def : game.getAchievementDefinitions()) {
                        defsByCode.put(def.getCode(), def);
                    }
                }

                for (Achievement achievement : entry.getValue()) {
                    AchievementDefinition def = defsByCode.get(achievement.getAchievementCode());
                    result.add(new AchievementWithGameDto(
                            achievement.getId().id(),
                            achievement.getAchievementCode(),
                            def != null ? def.getName() : achievement.getAchievementCode(),
                            def != null ? def.getDescription() : achievement.getDescription(),
                            gameId.id(),
                            game.getName(),
                            game.getIconUrl(),
                            achievement.getUnlockedAt().dateTime()
                    ));
                }
            } catch (Exception e) {
                log.warn("Could not process game {} for achievements: {}", gameId, e.getMessage());
            }
        }

        result.sort((a, b) -> b.unlockedAt().compareTo(a.unlockedAt()));

        return result;
    }
}
