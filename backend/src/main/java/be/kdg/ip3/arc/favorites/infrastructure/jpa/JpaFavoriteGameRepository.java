package be.kdg.ip3.arc.favorites.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaFavoriteGameRepository extends JpaRepository<JpaFavoriteGameEntity, String> {

    List<JpaFavoriteGameEntity> findByProfileId(String profileId);

    @Query("SELECT f.gameId FROM JpaFavoriteGameEntity f WHERE f.profileId = :profileId")
    List<String> findFavoriteGameIdsByProfileId(@Param("profileId") String profileId);

    Optional<JpaFavoriteGameEntity> findByProfileIdAndGameId(String profileId, String gameId);

    boolean existsByProfileIdAndGameId(String profileId, String gameId);

    void deleteByProfileIdAndGameId(String profileId, String gameId);

    int countByProfileId(String profileId);

    @Query("SELECT f FROM JpaFavoriteGameEntity f WHERE f.profileId = :profileId ORDER BY f.addedAt DESC")
    List<JpaFavoriteGameEntity> findByProfileIdOrderByAddedAtDesc(@Param("profileId") String profileId);
}
