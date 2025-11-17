package be.kdg.ip3.arc.gamecatalog.domain;

import java.util.List;
import java.util.Optional;


public interface GameRepository {
    Game save(Game game);
    Optional<Game> findById(GameId gameId);
    Optional<Game> findByName(String name);
    List<Game> findAll();
    List<Game> findAllActive();
    void delete(GameId gameId);
    boolean existsByName(String name);
}
