package be.kdg.ip3.arc.achievement.domain;

import be.kdg.ip3.arc.achievement.shared.AchievementId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository {
    Achievement save(Achievement achievement);

    Optional<Achievement> findById(AchievementId id);

    List<Achievement> findByProfileId(ProfileId profileId);

    List<Achievement> findByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    boolean existsByProfileIdAndGameIdAndAchievementCode(ProfileId profileId, GameId gameId, String achievementCode);
}
