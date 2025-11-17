package be.kdg.ip3.arc.gamecatalog.application;

import be.kdg.ip3.arc.gamecatalog.api.dto.GameDTO;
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
import java.util.stream.Collectors;

@Service
public class GameCatalogService {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogService.class);
    private final GameRepository gameRepository;
    private static final int HEARTBEAT_TIMEOUT_MINUTES = 5;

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

    public List<GameDTO> getAllGames() {
        return gameRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<Game> getAllGamesInternal() {
        return gameRepository.findAll();
    }

    public List<GameDTO> getActiveGames() {
        return gameRepository.findAllActive().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public GameDTO getGameById(String gameId) {
        Game game = gameRepository.findById(GameId.of(gameId))
                .orElseThrow(() -> new GameNotFoundException(gameId, "id"));
        return toDTO(game);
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

    private GameDTO toDTO(Game game) {
        return new GameDTO(
                game.getGameId().toString(),
                game.getName(),
                game.getDescription(),
                game.getVersion(),
                game.getIconUrl(),
                game.getGameUrl(),
                game.getStatus().name(),
                game.getRegisteredAt(),
                game.getLastHeartbeat(),
                game.isOnline(HEARTBEAT_TIMEOUT_MINUTES),
                game.getAchievements()
        );
    }
}
