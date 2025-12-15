package be.kdg.ip3.arc.achievement.application;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.achievement.domain.AchievementRepository;
import be.kdg.ip3.arc.achievementstore.application.AchievementStoreService;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AchievementService {

    private static final Logger log = LoggerFactory.getLogger(AchievementService.class);
    private static final int DEFAULT_CREDIT_REWARD = 50;

    private final AchievementRepository achievementRepository;
    private final AchievementStoreService achievementStoreService;
    private final GameRepository gameRepository;

    public AchievementService(AchievementRepository achievementRepository,
                              AchievementStoreService achievementStoreService,
                              GameRepository gameRepository) {
        this.achievementRepository = achievementRepository;
        this.achievementStoreService = achievementStoreService;
        this.gameRepository = gameRepository;
    }

    public Achievement unlockAchievement(ProfileId profileId, GameId gameId,
                                         String achievementCode, String description) {
        if (achievementRepository.existsByProfileIdAndGameIdAndAchievementCode(
                profileId, gameId, achievementCode)) {
            log.debug("Achievement {} already unlocked for profile {} in game {}",
                    achievementCode, profileId, gameId);
            return null;
        }

        Achievement achievement = new Achievement(profileId, gameId, achievementCode, description);
        Achievement saved = achievementRepository.save(achievement);

        log.info("✨ Achievement unlocked: {} for profile {} in game {}",
                achievementCode, profileId, gameId);

        int creditReward = getCreditRewardForAchievement(gameId, achievementCode);
        try {
            achievementStoreService.awardCredits(
                    profileId,
                    creditReward,
                    "Achievement unlocked: " + achievementCode,
                    saved.getId().id()
            );
            log.info("💰 Awarded {} credits for achievement {} to profile {}",
                    creditReward, achievementCode, profileId.id());
        } catch (Exception e) {
            log.error("Failed to award credits for achievement: {}", e.getMessage(), e);
        }

        return saved;
    }

    private int getCreditRewardForAchievement(GameId gameId, String achievementCode) {
        return gameRepository.findCreditRewardByGameIdAndAchievementCode(gameId, achievementCode)
                .orElse(DEFAULT_CREDIT_REWARD);
    }

    public List<Achievement> getAchievementsForProfile(ProfileId profileId) {
        return achievementRepository.findByProfileId(profileId);
    }

    public List<Achievement> getAchievementsForProfileAndGame(ProfileId profileId, GameId gameId) {
        return achievementRepository.findByProfileIdAndGameId(profileId, gameId);
    }

    public boolean isAchievementUnlocked(ProfileId profileId, GameId gameId, String achievementCode) {
        return achievementRepository.existsByProfileIdAndGameIdAndAchievementCode(
                profileId, gameId, achievementCode);
    }
}
