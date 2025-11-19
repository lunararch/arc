package be.kdg.ip3.arc.gamecatalog.application;

import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationRequest;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationResponse;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GameCatalogService {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogService.class);
    private final GameRepository gameRepository;

    public GameCatalogService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public GameRegistrationResponse registerGame(GameRegistrationRequest request) {
        log.info("Registering game: {}", request.getName());

        if (gameRepository.existsByName(request.getName())) {
            log.info("Game '{}' already exists, updating registration", request.getName());
            return updateExistingGame(request);
        }

        Game game = Game.create(
            request.getName(),
            request.getDescription(),
            request.getVersion(),
            request.getIconUrl(),
            request.getGameUrl()
        );

        if (request.getAchievements() != null && !request.getAchievements().isEmpty()) {
            game.updateDetails(
                    request.getDescription(),
                    request.getVersion(),
                    request.getIconUrl(),
                    request.getGameUrl(),
                    request.getAchievements()
            );
        }

        Game savedGame = gameRepository.save(game);
        log.info("Successfully registered game with ID: {}", savedGame.getGameId());

        return new GameRegistrationResponse(
                savedGame.getGameId().toString(),
                savedGame.getName(),
                "REGISTERED",
                "Game successfully registered"
        );
    }

    private GameRegistrationResponse updateExistingGame(GameRegistrationRequest request) {
        Game existingGame = gameRepository.findByName(request.getName())
                .orElseThrow(() -> new GameNotFoundException("Game not found: " + request.getName()));

        existingGame.updateDetails(
                request.getDescription(),
                request.getVersion(),
                request.getIconUrl(),
                request.getGameUrl(),
                request.getAchievements()
        );

        Game updatedGame = gameRepository.save(existingGame);

        return new GameRegistrationResponse(
                updatedGame.getGameId().toString(),
                updatedGame.getName(),
                "UPDATED",
                "Game registration updated"
        );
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

    public Game getGameById(String gameId) {
        return gameRepository.findById(GameId.of(gameId))
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
    }

    public void updateHeartbeat(String gameId) {
        Game game = gameRepository.findById(GameId.of(gameId))
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
        
        game.updateHeartbeat();
        gameRepository.save(game);
        log.debug("Updated heartbeat for game: {}", game.getName());
    }

    public void deactivateGame(String gameId) {
        Game game = gameRepository.findById(GameId.of(gameId))
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
        
        game.deactivate();
        gameRepository.save(game);
        log.info("Deactivated game: {}", game.getName());
    }

    public Optional<String> findGameIdByNameIgnoreCase(String name) {
        return gameRepository.findByNameIgnoreCase(name)
                .map(game -> game.getGameId().toString());
    }

}
