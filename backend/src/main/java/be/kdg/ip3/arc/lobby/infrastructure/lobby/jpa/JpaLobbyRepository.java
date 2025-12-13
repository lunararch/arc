package be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa;

import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {
    List<JpaLobbyEntity> findByGameId(String gameId);
    
    List<JpaLobbyEntity> findByGameIdAndStatus(String gameId, LobbyStatus status);

    Optional<JpaLobbyEntity> findById(String lobbyId);

    boolean existsById(String lobbyId);
    
    Optional<JpaLobbyEntity> findByExternalGameId(String externalGameId);
    
    List<JpaLobbyEntity> findByStatus(LobbyStatus status);
    
    List<JpaLobbyEntity> findByStatusOrderByEndedAtDesc(LobbyStatus status);

    @Query("SELECT COUNT(p) FROM JpaLobbyEntity l JOIN l.participantIds p WHERE l.gameId = :gameId AND l.status = 'IN_PROGRESS'")
    int countPlayersInGameByGameId(@Param("gameId") String gameId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l WHERE l.winnerId = :profileId AND l.status = 'COMPLETED'")
    long countWinsByProfileId(@Param("profileId") String profileId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l WHERE l.loserId = :profileId AND l.status = 'COMPLETED'")
    long countLossesByProfileId(@Param("profileId") String profileId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l JOIN l.participantIds p WHERE p = :profileId AND l.status = 'COMPLETED' AND (l.winnerId IS NULL AND l.loserId IS NULL)")
    long countDrawsByProfileId(@Param("profileId") String profileId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l WHERE l.winnerId = :profileId AND l.gameId = :gameId AND l.status = 'COMPLETED'")
    long countWinsByProfileIdAndGameId(@Param("profileId") String profileId, @Param("gameId") String gameId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l WHERE l.loserId = :profileId AND l.gameId = :gameId AND l.status = 'COMPLETED'")
    long countLossesByProfileIdAndGameId(@Param("profileId") String profileId, @Param("gameId") String gameId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l JOIN l.participantIds p WHERE p = :profileId AND l.gameId = :gameId AND l.status = 'COMPLETED' AND (l.winnerId IS NULL AND l.loserId IS NULL)")
    long countDrawsByProfileIdAndGameId(@Param("profileId") String profileId, @Param("gameId") String gameId);

    @Query("SELECT DISTINCT l.gameId FROM JpaLobbyEntity l JOIN l.participantIds p WHERE p = :profileId AND l.status = 'COMPLETED'")
    List<String> findDistinctGameIdsByProfileId(@Param("profileId") String profileId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l JOIN l.participantIds p WHERE p = :profileId AND l.status = 'COMPLETED'")
    long countCompletedGamesByProfileId(@Param("profileId") String profileId);

    @Query("SELECT COUNT(l) FROM JpaLobbyEntity l JOIN l.participantIds p WHERE p = :profileId AND l.gameId = :gameId AND l.status = 'COMPLETED'")
    long countCompletedGamesByProfileIdAndGameId(@Param("profileId") String profileId, @Param("gameId") String gameId);
}
