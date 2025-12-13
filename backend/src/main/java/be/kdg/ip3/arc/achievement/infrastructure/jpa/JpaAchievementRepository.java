package be.kdg.ip3.arc.achievement.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaAchievementRepository extends JpaRepository<JpaAchievementEntity, String> {
    List<JpaAchievementEntity> findByProfileId(String profileId);

    List<JpaAchievementEntity> findByProfileIdAndGameId(String profileId, String gameId);

    boolean existsByProfileIdAndGameIdAndAchievementCode(String profileId, String gameId, String achievementCode);
}
