package be.kdg.ip3.arc.lobby.domain;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LobbyRepository {
    Lobby save(Lobby lobby);
    
    Optional<Lobby> findById(LobbyId lobbyId);
    
    List<Lobby> findByGameId(GameId gameId);
    
    List<Lobby> findByGameIdAndStatus(GameId gameId, LobbyStatus status);
    
    void delete(Lobby lobby);
    
    boolean existsById(LobbyId lobbyId);
    
    Optional<Lobby> findByExternalGameId(GameId externalGameId);
    
    List<Lobby> findByStatus(LobbyStatus status);
    
    List<Lobby> findByStatusOrderByEndedAtDesc(LobbyStatus status);

    int countPlayersInGameByGameId(GameId gameId);

    long countWinsByProfileId(ProfileId profileId);

    long countLossesByProfileId(ProfileId profileId);

    long countDrawsByProfileId(ProfileId profileId);

    long countWinsByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    long countLossesByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    long countDrawsByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    List<GameId> findDistinctGameIdsByProfileId(ProfileId profileId);

    long countCompletedGamesByProfileId(ProfileId profileId);

    long countCompletedGamesByProfileIdAndGameId(ProfileId profileId, GameId gameId);
}
