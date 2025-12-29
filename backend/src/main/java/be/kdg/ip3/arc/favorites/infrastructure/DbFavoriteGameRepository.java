package be.kdg.ip3.arc.favorites.infrastructure;

import be.kdg.ip3.arc.favorites.domain.FavoriteGame;
import be.kdg.ip3.arc.favorites.domain.FavoriteGameRepository;
import be.kdg.ip3.arc.favorites.infrastructure.jpa.JpaFavoriteGameEntity;
import be.kdg.ip3.arc.favorites.infrastructure.jpa.JpaFavoriteGameRepository;
import be.kdg.ip3.arc.favorites.shared.FavoriteId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbFavoriteGameRepository implements FavoriteGameRepository {

    private final JpaFavoriteGameRepository jpaRepository;

    public DbFavoriteGameRepository(JpaFavoriteGameRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public FavoriteGame save(FavoriteGame favoriteGame) {
        JpaFavoriteGameEntity entity = JpaFavoriteGameEntity.fromDomain(favoriteGame);
        JpaFavoriteGameEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Optional<FavoriteGame> findById(FavoriteId id) {
        return jpaRepository.findById(id.id()).map(JpaFavoriteGameEntity::toDomain);
    }

    @Override
    public List<FavoriteGame> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileIdOrderByAddedAtDesc(profileId.id())
                .stream()
                .map(JpaFavoriteGameEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<GameId> findFavoriteGameIdsByProfileId(ProfileId profileId) {
        return jpaRepository.findFavoriteGameIdsByProfileId(profileId.id())
                .stream()
                .map(GameId::of)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<FavoriteGame> findByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaRepository.findByProfileIdAndGameId(profileId.id(), gameId.id())
                .map(JpaFavoriteGameEntity::toDomain);
    }

    @Override
    public boolean existsByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        return jpaRepository.existsByProfileIdAndGameId(profileId.id(), gameId.id());
    }

    @Override
    public void delete(FavoriteGame favoriteGame) {
        jpaRepository.deleteById(favoriteGame.getId().id());
    }

    @Override
    @Transactional
    public void deleteByProfileIdAndGameId(ProfileId profileId, GameId gameId) {
        jpaRepository.deleteByProfileIdAndGameId(profileId.id(), gameId.id());
    }

    @Override
    public int countByProfileId(ProfileId profileId) {
        return jpaRepository.countByProfileId(profileId.id());
    }
}
