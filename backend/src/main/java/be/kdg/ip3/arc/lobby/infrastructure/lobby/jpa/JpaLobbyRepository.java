package be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa;

import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
