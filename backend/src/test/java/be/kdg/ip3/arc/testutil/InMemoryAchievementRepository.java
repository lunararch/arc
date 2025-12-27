package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.achievement.domain.Achievement;
import be.kdg.ip3.arc.achievement.domain.AchievementRepository;
import be.kdg.ip3.arc.achievement.shared.AchievementId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryAchievementRepository implements AchievementRepository {

    private final Map<String, Achievement> achievements = new ConcurrentHashMap<>();

    @Override
    public Achievement save(Achievement achievement) {
        achievements.put(achievement.getId().id(), achievement);
        return achievement;
    }

    @Override
    public Optional<Achievement> findById(AchievementId id) {
        return Optional.ofNullable(achievements.get(id.id()));
    }

    @Override
    public List<Achievement> findByProfileId(ProfileId profileId) {
        return achievements.values().stream()
                .filter(a -> a.getProfileId().equals(profileId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Achievement> findByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return achievements.values().stream()
                .filter(a -> a.getProfileId().equals(profileId) && a.getGameId().equals(gameId))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByProfileIdAndGameIdAndAchievementCode(ProfileId profileId, GameId gameId, String achievementCode) {
        return achievements.values().stream()
                .anyMatch(a -> a.getProfileId().equals(profileId) 
                        && a.getGameId().equals(gameId) 
                        && a.getAchievementCode().equals(achievementCode.trim().toUpperCase()));
    }

    public void clear() {
        achievements.clear();
    }

    public int count() {
        return achievements.size();
    }

    public List<Achievement> findAll() {
        return new ArrayList<>(achievements.values());
    }
}
