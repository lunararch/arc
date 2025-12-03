package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationRequest;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationResponse;
import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameAlreadyExistsException;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameCatalogServiceSociableTest {

    GameCatalogService gameCatalogService;

    @Mock
    GameRepository gameRepository;

    @Captor
    ArgumentCaptor<Game> gameCaptor;

    @BeforeEach
    void setUp() {
        gameCatalogService = new GameCatalogService(gameRepository);
    }

    @Test
    void registerGame_withValidRequest_registersSuccessfully() {
        GameRegistrationRequest request = new GameRegistrationRequest(
                "Tic Tac Toe",
                "A classic game",
                "1.0.0",
                "https://example.com/icon.png",
                "https://example.com/game",
                null
        );

        when(gameRepository.existsByName(request.getName())).thenReturn(false);
        when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GameRegistrationResponse response = gameCatalogService.registerGame(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Tic Tac Toe");
        assertThat(response.getStatus()).isEqualTo("REGISTERED");
        assertThat(response.getMessage()).isEqualTo("Game successfully registered");

        verify(gameRepository).save(gameCaptor.capture());
        Game savedGame = gameCaptor.getValue();
        assertThat(savedGame.getName()).isEqualTo("Tic Tac Toe");
        assertThat(savedGame.getDescription()).isEqualTo("A classic game");
        assertThat(savedGame.getVersion()).isEqualTo("1.0.0");
        assertThat(savedGame.getStatus()).isEqualTo(GameStatus.ACTIVE);
    }

    @Test
    void registerGame_withAchievements_registersWithAchievements() {
        List<String> achievements = List.of("First Win", "Master", "Perfect Game");
        GameRegistrationRequest request = new GameRegistrationRequest(
                "Chess",
                "The strategic board game",
                "2.0.0",
                "https://example.com/chess-icon.png",
                "https://example.com/chess",
                achievements
        );

        when(gameRepository.existsByName(request.getName())).thenReturn(false);
        when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GameRegistrationResponse response = gameCatalogService.registerGame(request);

        assertThat(response).isNotNull();

        verify(gameRepository).save(gameCaptor.capture());
        Game savedGame = gameCaptor.getValue();
        assertThat(savedGame.getAchievements()).containsExactlyInAnyOrderElementsOf(achievements);
    }

    @Test
    void registerGame_whenGameAlreadyExists_throwsException() {
        GameRegistrationRequest request = new GameRegistrationRequest(
                "Existing Game",
                "Description",
                "1.0.0",
                null,
                "https://example.com/game",
                null
        );

        when(gameRepository.existsByName(request.getName())).thenReturn(true);

        assertThatThrownBy(() -> gameCatalogService.registerGame(request))
                .isInstanceOf(GameAlreadyExistsException.class)
                .hasMessageContaining("Game with name 'Existing Game' is already registered");

        verify(gameRepository, never()).save(any());
    }

    @Test
    void getAllGames_returnsAllGamesWithFilters() {
        Game game1 = createTestGame("game-1", "Chess");
        Game game2 = createTestGame("game-2", "Checkers");

        when(gameRepository.findAllWithFilters("Chess", "name", "asc")).thenReturn(List.of(game1));

        List<Game> result = gameCatalogService.getAllGames("Chess", "name", "asc");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getName()).isEqualTo("Chess");

        verify(gameRepository).findAllWithFilters("Chess", "name", "asc");
    }

    @Test
    void getActiveGames_returnsOnlyActiveGames() {
        Game activeGame = createTestGame("game-1", "Chess");
        List<Game> games = List.of(activeGame);

        when(gameRepository.findAllActiveWithFilters(null, null, null)).thenReturn(games);

        List<Game> result = gameCatalogService.getActiveGames(null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getStatus()).isEqualTo(GameStatus.ACTIVE);

        verify(gameRepository).findAllActiveWithFilters(null, null, null);
    }

    @Test
    void getGameById_whenExists_returnsGame() {
        String gameId = "game-123";
        Game game = createTestGame(gameId, "Test Game");

        when(gameRepository.findById(GameId.of(gameId))).thenReturn(Optional.of(game));

        Game result = gameCatalogService.getGameById(gameId);

        assertThat(result).isNotNull();
        assertThat(result.getGameId().value()).isEqualTo(gameId);
        assertThat(result.getName()).isEqualTo("Test Game");
    }

    @Test
    void getGameById_whenNotExists_throwsException() {
        String gameId = "non-existent-game";

        when(gameRepository.findById(GameId.of(gameId))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameCatalogService.getGameById(gameId))
                .isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining("Game not found with id: " + gameId);
    }

    @Test
    void updateHeartbeat_updatesLastHeartbeat() {
        String gameId = "game-123";
        Game game = createTestGame(gameId, "Test Game");
        LocalDateTime oldHeartbeat = game.getLastHeartbeat();

        when(gameRepository.findById(GameId.of(gameId))).thenReturn(Optional.of(game));
        when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> invocation.getArgument(0));

        gameCatalogService.updateHeartbeat(gameId);

        verify(gameRepository).save(gameCaptor.capture());
        Game savedGame = gameCaptor.getValue();
        assertThat(savedGame.getLastHeartbeat()).isAfterOrEqualTo(oldHeartbeat);
        assertThat(savedGame.getStatus()).isEqualTo(GameStatus.ACTIVE);
    }

    @Test
    void updateHeartbeat_whenGameNotFound_throwsException() {
        String gameId = "non-existent-game";

        when(gameRepository.findById(GameId.of(gameId))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameCatalogService.updateHeartbeat(gameId))
                .isInstanceOf(GameNotFoundException.class);

        verify(gameRepository, never()).save(any());
    }

    @Test
    void deactivateGame_changesStatusToInactive() {
        String gameId = "game-123";
        Game game = createTestGame(gameId, "Test Game");

        when(gameRepository.findById(GameId.of(gameId))).thenReturn(Optional.of(game));
        when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> invocation.getArgument(0));

        gameCatalogService.deactivateGame(gameId);

        verify(gameRepository).save(gameCaptor.capture());
        Game savedGame = gameCaptor.getValue();
        assertThat(savedGame.getStatus()).isEqualTo(GameStatus.INACTIVE);
    }

    @Test
    void deactivateGame_whenGameNotFound_throwsException() {
        String gameId = "non-existent-game";

        when(gameRepository.findById(GameId.of(gameId))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gameCatalogService.deactivateGame(gameId))
                .isInstanceOf(GameNotFoundException.class);

        verify(gameRepository, never()).save(any());
    }

    @Test
    void findGameIdByNameIgnoreCase_whenExists_returnsGameId() {
        String gameName = "Chess";
        Game game = createTestGame("game-123", "Chess");

        when(gameRepository.findByNameIgnoreCase(gameName)).thenReturn(Optional.of(game));

        Optional<String> result = gameCatalogService.findGameIdByNameIgnoreCase(gameName);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("game-123");
    }

    @Test
    void findGameIdByNameIgnoreCase_whenNotExists_returnsEmpty() {
        String gameName = "Non-existent Game";

        when(gameRepository.findByNameIgnoreCase(gameName)).thenReturn(Optional.empty());

        Optional<String> result = gameCatalogService.findGameIdByNameIgnoreCase(gameName);

        assertThat(result).isEmpty();
    }

    private Game createTestGame(String gameId, String name) {
        return Game.reconstruct(
                GameId.of(gameId),
                name,
                "Test description",
                "1.0.0",
                "https://example.com/icon.png",
                "https://example.com/game",
                GameStatus.ACTIVE,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusMinutes(1),
                null
        );
    }
}
