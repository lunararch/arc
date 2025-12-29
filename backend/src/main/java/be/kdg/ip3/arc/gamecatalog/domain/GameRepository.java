package be.kdg.ip3.arc.gamecatalog.domain;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;

import java.util.List;
import java.util.Optional;


public interface GameRepository {
    Game save(Game game);
    Optional<Game> findById(GameId gameId);
    Optional<Game> findByNameIgnoreCase(String name);
    List<Game> findAll();
    List<Game> findAllActive();
    List<Game> findAllWithFilters(String search, String sortBy, String sortOrder);
    List<Game> findAllActiveWithFilters(String search, String sortBy, String sortOrder);
    void delete(GameId gameId);
    boolean existsByName(String name);
    Optional<Integer> findCreditRewardByGameIdAndAchievementCode(GameId gameId, String achievementCode);

    List<Game> findAllByIds(List<GameId> gameIds);
}
