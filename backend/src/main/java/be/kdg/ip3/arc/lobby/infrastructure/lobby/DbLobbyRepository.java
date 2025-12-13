package be.kdg.ip3.arc.lobby.infrastructure.lobby;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.lobby.domain.LobbyStatus;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyEntity;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyRepository;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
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
    public Optional<Lobby> findById(LobbyId lobbyId) {
        return jpaLobbyRepository.findById(lobbyId.id()).map(JpaLobbyEntity::toDomain);

    }

    @Override
    public List<Lobby> findByGameId(GameId gameId) {
        return jpaLobbyRepository.findByGameId(gameId.id()).stream()
                .map(JpaLobbyEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> findByGameIdAndStatus(GameId gameId, LobbyStatus status) {
        return jpaLobbyRepository.findByGameIdAndStatus(gameId.id(), status).stream()
                .map(JpaLobbyEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Lobby lobby) {
        JpaLobbyEntity jpaLobbyEntity = JpaLobbyEntity.fromDomain(lobby);
        jpaLobbyRepository.delete(jpaLobbyEntity);
    }

    @Override
    public boolean existsById(LobbyId lobbyId) {
        return jpaLobbyRepository.existsById(lobbyId.id());
    }

    @Override
    public Optional<Lobby> findByExternalGameId(GameId externalGameId) {
        return jpaLobbyRepository.findByExternalGameId(externalGameId.id()).map(JpaLobbyEntity::toDomain);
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

    @Override
    public int countPlayersInGameByGameId(GameId gameId) {
        return jpaLobbyRepository.countPlayersInGameByGameId(gameId.id());
    }

    @Override
    public long countWinsByProfileId(ProfileId profileId) {
        return jpaLobbyRepository.countWinsByProfileId(profileId.id());
    }

    @Override
    public long countLossesByProfileId(ProfileId profileId) {
        return jpaLobbyRepository.countLossesByProfileId(profileId.id());
    }

    @Override
    public long countDrawsByProfileId(ProfileId profileId) {
        return jpaLobbyRepository.countDrawsByProfileId(profileId.id());
    }

    @Override
    public long countWinsByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaLobbyRepository.countWinsByProfileIdAndGameId(profileId.id(), gameId.id());
    }

    @Override
    public long countLossesByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaLobbyRepository.countLossesByProfileIdAndGameId(profileId.id(), gameId.id());
    }

    @Override
    public long countDrawsByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaLobbyRepository.countDrawsByProfileIdAndGameId(profileId.id(), gameId.id());
    }

    @Override
    public List<GameId> findDistinctGameIdsByProfileId(ProfileId profileId) {
        return jpaLobbyRepository.findDistinctGameIdsByProfileId(profileId.id()).stream()
                .map(GameId::of)
                .collect(Collectors.toList());
    }

    @Override
    public long countCompletedGamesByProfileId(ProfileId profileId) {
        return jpaLobbyRepository.countCompletedGamesByProfileId(profileId.id());
    }

    @Override
    public long countCompletedGamesByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaLobbyRepository.countCompletedGamesByProfileIdAndGameId(profileId.id(), gameId.id());
    }
}
