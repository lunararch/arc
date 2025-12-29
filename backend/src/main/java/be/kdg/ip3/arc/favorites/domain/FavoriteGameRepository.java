package be.kdg.ip3.arc.favorites.domain;

import be.kdg.ip3.arc.favorites.shared.FavoriteId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteGameRepository {

    FavoriteGame save(FavoriteGame favoriteGame);

    Optional<FavoriteGame> findById(FavoriteId id);

    List<FavoriteGame> findByProfileId(ProfileId profileId);

    List<GameId> findFavoriteGameIdsByProfileId(ProfileId profileId);

    Optional<FavoriteGame> findByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    boolean existsByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    void delete(FavoriteGame favoriteGame);

    void deleteByProfileIdAndGameId(ProfileId profileId, GameId gameId);

    int countByProfileId(ProfileId profileId);
}
