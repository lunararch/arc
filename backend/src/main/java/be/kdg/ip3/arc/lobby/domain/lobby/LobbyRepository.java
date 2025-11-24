package be.kdg.ip3.arc.lobby.domain.lobby;

import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LobbyRepository {
    Lobby save(Lobby lobby);
    
    Optional<Lobby> findById(String lobbyId);
    
    List<Lobby> findByGameId(String gameId);
    
    List<Lobby> findByGameIdAndStatus(String gameId, LobbyStatus status);
    
    void delete(Lobby lobby);
    
    boolean existsById(String lobbyId);
    
    Optional<Lobby> findByExternalGameId(String externalGameId);
    
    List<Lobby> findByStatus(LobbyStatus status);
    
    List<Lobby> findByStatusOrderByEndedAtDesc(LobbyStatus status);
}
