package be.kdg.ip3.arc.gamecatalog.shared;

import be.kdg.ip3.arc.gamecatalog.domain.Game;

import java.util.List;
import java.util.Optional;

public interface GameCatalogFacade {

    List<Game> getActiveGames(String search, String sortBy, String sortOrder);

    Game getGameById(GameId gameId);

    Optional<String> findGameIdByNameIgnoreCase(String name);

    void updateHeartbeat(GameId gameId);

    void deactivateGame(GameId gameId);
}
