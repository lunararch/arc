package be.kdg.ip3.arc.gamecatalog.application;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameAlreadyExistsException;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import be.kdg.ip3.arc.gamecatalog.shared.GameCatalogFacade;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class GameCatalogService implements GameCatalogFacade {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogService.class);
    private final GameRepository gameRepository;

    public GameCatalogService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Game registerGame(String name, String description, String version,
                             String iconUrl, String gameUrl, List<AchievementDefinition> achievementDefinitions) {
        return registerGame(name, description, version, iconUrl, gameUrl, achievementDefinitions, null, null,null);
    }

    public Game registerGame(String name, String description, String version,
                             String iconUrl, String gameUrl, List<AchievementDefinition> achievementDefinitions,
                             BigDecimal price, String currency, String rules) {
        log.info("Registering game: {}", name);

        if (gameRepository.existsByName(name)) {
            log.warn("Game '{}' already exists, rejecting registration", name);
            throw new GameAlreadyExistsException(name);
        }

        Game game = Game.create(name, description, version, iconUrl, gameUrl, achievementDefinitions, price, currency);

        Game savedGame = gameRepository.save(game);
        log.info("Successfully registered game with ID: {}", savedGame.getGameId());
        savedGame.updateRules(rules);
        gameRepository.save(savedGame);

        return savedGame;
    }

    public List<Game> getAllGames(String search, String sortBy, String sortOrder) {
        return gameRepository.findAllWithFilters(search, sortBy, sortOrder);
    }

    List<Game> getAllGamesInternal() {
        return gameRepository.findAll();
    }

    public List<Game> getActiveGames(String search, String sortBy, String sortOrder) {
        return gameRepository.findAllActiveWithFilters(search, sortBy, sortOrder);
    }

    public Game getGameById(GameId gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
    }

    public void updateHeartbeat(GameId gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
        
        game.updateHeartbeat();
        gameRepository.save(game);
        log.debug("Updated heartbeat for game: {}", game.getName());
    }

    public void deactivateGame(GameId gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
        
        game.deactivate();
        gameRepository.save(game);
        log.info("Deactivated game: {}", game.getName());
    }

    public Optional<String> findGameIdByNameIgnoreCase(String name) {
        return gameRepository.findByNameIgnoreCase(name)
                .map(game -> game.getGameId().toString());
    }

    public void updateGameRules(String name, String rules) {
        gameRepository.findByNameIgnoreCase(name)
                .ifPresent(game -> {
                    game.updateRules(rules);
                    gameRepository.save(game);
                    log.info("Updated rules for game: {}", game.getName());
                });
    }

}
