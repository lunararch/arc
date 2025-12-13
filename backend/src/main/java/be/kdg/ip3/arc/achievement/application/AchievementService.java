package be.kdg.ip3.arc.achievement.application;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.achievement.domain.AchievementRepository;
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

    private final AchievementRepository achievementRepository;

    public AchievementService(AchievementRepository achievementRepository) {
        this.achievementRepository = achievementRepository;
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

        return saved;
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
