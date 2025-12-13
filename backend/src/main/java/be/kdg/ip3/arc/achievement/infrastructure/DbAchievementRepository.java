package be.kdg.ip3.arc.achievement.infrastructure;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.achievement.domain.AchievementRepository;
import be.kdg.ip3.arc.achievement.infrastructure.jpa.JpaAchievementEntity;
import be.kdg.ip3.arc.achievement.infrastructure.jpa.JpaAchievementRepository;
import be.kdg.ip3.arc.achievement.shared.AchievementId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbAchievementRepository implements AchievementRepository {

    private final JpaAchievementRepository jpaRepository;

    public DbAchievementRepository(JpaAchievementRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Achievement save(Achievement achievement) {
        JpaAchievementEntity entity = JpaAchievementEntity.fromDomain(achievement);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<Achievement> findById(AchievementId id) {
        return jpaRepository.findById(id.id())
                .map(JpaAchievementEntity::toDomain);
    }

    @Override
    public List<Achievement> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileId(profileId.id()).stream()
                .map(JpaAchievementEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Achievement> findByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaRepository.findByProfileIdAndGameId(profileId.id(), gameId.id()).stream()
                .map(JpaAchievementEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByProfileIdAndGameIdAndAchievementCode(ProfileId profileId, GameId gameId, String achievementCode) {
        return jpaRepository.existsByProfileIdAndGameIdAndAchievementCode(
                profileId.id(),
                gameId.id(),
                achievementCode.trim().toUpperCase()
        );
    }
}
