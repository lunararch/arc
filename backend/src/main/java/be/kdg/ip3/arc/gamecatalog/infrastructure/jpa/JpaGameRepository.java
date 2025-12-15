package be.kdg.ip3.arc.gamecatalog.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaGameRepository extends JpaRepository<JpaGameEntity, String> {
    Optional<JpaGameEntity> findByName(String name);

    Optional<JpaGameEntity> findByNameIgnoreCase(String name);

    List<JpaGameEntity> findByStatus(GameStatus status);

    boolean existsByName(String name);

    @Query("SELECT g FROM JpaGameEntity g WHERE " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(g.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(g.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<JpaGameEntity> findAllWithSearch(@Param("search") String search);

    @Query("SELECT g FROM JpaGameEntity g WHERE g.status = 'ACTIVE' AND " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(g.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(g.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<JpaGameEntity> findAllActiveWithSearch(@Param("search") String search);

    @Query("SELECT ad.creditReward FROM JpaGameEntity g " +
            "JOIN g.achievementDefinitions ad " +
            "WHERE g.id = :gameId AND LOWER(ad.code) = LOWER(:achievementCode)")
    Optional<Integer> findCreditRewardByGameIdAndAchievementCode(
            @Param("gameId") String gameId,
            @Param("achievementCode") String achievementCode);
}
