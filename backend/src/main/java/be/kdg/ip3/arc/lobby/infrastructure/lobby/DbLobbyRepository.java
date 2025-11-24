package be.kdg.ip3.arc.lobby.infrastructure.lobby;

import be.kdg.ip3.arc.lobby.domain.lobby.Lobby;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.lobby.LobbyStatus;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyEntity;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbLobbyRepository implements LobbyRepository {

    private final JpaLobbyRepository jpaLobbyRepository;

    public DbLobbyRepository(JpaLobbyRepository jpaLobbyRepository) {
        this.jpaLobbyRepository = jpaLobbyRepository;
    }

    @Override
    public Lobby save(Lobby lobby) {
        JpaLobbyEntity jpaLobbyEntity = JpaLobbyEntity.fromDomain(lobby);
        return jpaLobbyRepository.save(jpaLobbyEntity).toDomain();
    }

    @Override
    public Optional<Lobby> findById(String lobbyId) {
        return jpaLobbyRepository.findById(lobbyId).map(JpaLobbyEntity::toDomain);

    }

    @Override
    public List<Lobby> findByGameId(String gameId) {
        return jpaLobbyRepository.findByGameId(gameId).stream()
                .map(JpaLobbyEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> findByGameIdAndStatus(String gameId, LobbyStatus status) {
        return jpaLobbyRepository.findByGameIdAndStatus(gameId, status).stream()
                .map(JpaLobbyEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Lobby lobby) {
        JpaLobbyEntity jpaLobbyEntity = JpaLobbyEntity.fromDomain(lobby);
        jpaLobbyRepository.delete(jpaLobbyEntity);
    }

    @Override
    public boolean existsById(String lobbyId) {
        return jpaLobbyRepository.existsById(lobbyId);
    }

    @Override
    public Optional<Lobby> findByExternalGameId(String externalGameId) {
        return jpaLobbyRepository.findByExternalGameId(externalGameId).map(JpaLobbyEntity::toDomain);
    }

    @Override
    public List<Lobby> findByStatus(LobbyStatus status) {
        return jpaLobbyRepository.findByStatus(status).stream()
                .map(JpaLobbyEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> findByStatusOrderByEndedAtDesc(LobbyStatus status) {
        return jpaLobbyRepository.findByStatusOrderByEndedAtDesc(status).stream()
                .map(JpaLobbyEntity::toDomain)
                .collect(Collectors.toList());
    }
}
