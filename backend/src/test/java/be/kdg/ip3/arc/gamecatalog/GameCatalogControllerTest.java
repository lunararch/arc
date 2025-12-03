package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.gamecatalog.api.dto.GameRegistrationRequest;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;


@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@SpringBootTest
@DisplayName("GameCatalogController")
class GameCatalogControllerTest {

    private static final String ADMIN_USER_ID = "admin-user-123";
    private static final String ADMIN_USERNAME = "admin";
    private static final String PLAYER_USER_ID = "player-user-123";
    private static final String PLAYER_USERNAME = "player";
    @Autowired
    MockMvcTester mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    GameRepository gameRepository;

    private JwtRequestPostProcessor adminJwt() {
        return jwt()
                .jwt(j -> j.subject(ADMIN_USER_ID).claim("preferred_username", ADMIN_USERNAME))
                .authorities(new SimpleGrantedAuthority("ROLE_admin"));
    }

    private JwtRequestPostProcessor playerJwt() {
        return jwt()
                .jwt(j -> j.subject(PLAYER_USER_ID).claim("preferred_username", PLAYER_USERNAME))
                .authorities(new SimpleGrantedAuthority("ROLE_player"));
    }

    private Game createTestGame(String gameId, String name) {
        return Game.reconstruct(
                GameId.of(gameId),
                name,
                "A test game description",
                "1.0.0",
                "http://example.com/icon.png",
                "http://example.com/game",
                GameStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now(),
                List.of("First Win", "Champion")
        );
    }

    @Nested
    @DisplayName("POST /api/games/register")
    class RegisterGameTests {

        @Test
        @DisplayName("with valid request creates game")
        void withValidRequest_createsGame() throws Exception {
            GameRegistrationRequest request = new GameRegistrationRequest(
                    "Chess",
                    "A classic strategy game",
                    "1.0.0",
                    "http://example.com/chess.png",
                    "http://example.com/chess",
                    List.of("Checkmate", "Quick Win")
            );

            when(gameRepository.existsByName("Chess")).thenReturn(false);
            when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> {
                Game game = invocation.getArgument(0);
                return Game.reconstruct(
                        GameId.of("game-chess-123"),
                        game.getName(),
                        game.getDescription(),
                        game.getVersion(),
                        game.getIconUrl(),
                        game.getGameUrl(),
                        game.getStatus(),
                        game.getRegisteredAt(),
                        game.getLastHeartbeat(),
                        game.getAchievements()
                );
            });

            assertThat(mockMvc.post()
                    .uri("/api/games/register")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(adminJwt()))
                    .hasStatus(CREATED)
                    .bodyJson()
                    .hasPathSatisfying("$.name", value -> value.assertThat().isEqualTo("Chess"))
                    .hasPathSatisfying("$.status", value -> value.assertThat().isEqualTo("REGISTERED"));
        }

        @Test
        @DisplayName("with existing name returns conflict")
        void withExistingName_returnsConflict() throws Exception {
            GameRegistrationRequest request = new GameRegistrationRequest(
                    "Chess",
                    "A classic strategy game",
                    "1.0.0",
                    "http://example.com/chess.png",
                    "http://example.com/chess",
                    null
            );

            when(gameRepository.existsByName("Chess")).thenReturn(true);

            assertThat(mockMvc.post()
                    .uri("/api/games/register")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(adminJwt()))
                    .hasStatus(CONFLICT);
        }

        @Test
        @DisplayName("with player role returns forbidden")
        void withPlayerRole_returnsForbidden() throws Exception {
            GameRegistrationRequest request = new GameRegistrationRequest(
                    "Chess",
                    "A classic strategy game",
                    "1.0.0",
                    "http://example.com/chess.png",
                    "http://example.com/chess",
                    null
            );

            assertThat(mockMvc.post()
                    .uri("/api/games/register")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(FORBIDDEN);
        }
    }

    @Nested
    @DisplayName("GET /api/games")
    class GetAllGamesTests {

        @Test
        @DisplayName("returns all games")
        void returnsAllGames() {
            Game game1 = createTestGame("game-1", "Chess");
            Game game2 = createTestGame("game-2", "Checkers");

            when(gameRepository.findAllWithFilters(null, null, null)).thenReturn(List.of(game1, game2));

            assertThat(mockMvc.get()
                    .uri("/api/games"))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].name", value -> value.assertThat().isEqualTo("Chess"))
                    .hasPathSatisfying("$.[1].name", value -> value.assertThat().isEqualTo("Checkers"));
        }

        @Test
        @DisplayName("with search filter filters results")
        void withSearchFilter_filtersResults() {
            Game game = createTestGame("game-1", "Chess");

            when(gameRepository.findAllWithFilters("Chess", null, null)).thenReturn(List.of(game));

            assertThat(mockMvc.get()
                    .uri("/api/games?search=Chess"))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].name", value -> value.assertThat().isEqualTo("Chess"));
        }

        @Test
        @DisplayName("with sorting returns sorted results")
        void withSorting_returnsSortedResults() {
            Game game1 = createTestGame("game-1", "Apple Game");
            Game game2 = createTestGame("game-2", "Banana Game");

            when(gameRepository.findAllWithFilters(null, "name", "asc")).thenReturn(List.of(game1, game2));

            assertThat(mockMvc.get()
                    .uri("/api/games?sortBy=name&sortOrder=asc"))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].name", value -> value.assertThat().isEqualTo("Apple Game"))
                    .hasPathSatisfying("$.[1].name", value -> value.assertThat().isEqualTo("Banana Game"));
        }
    }

    @Nested
    @DisplayName("GET /api/games/active")
    class GetActiveGamesTests {

        @Test
        @DisplayName("returns only active games")
        void returnsOnlyActiveGames() {
            Game activeGame = createTestGame("game-1", "Active Chess");

            when(gameRepository.findAllActiveWithFilters(null, null, null)).thenReturn(List.of(activeGame));

            assertThat(mockMvc.get()
                    .uri("/api/games/active"))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].name", value -> value.assertThat().isEqualTo("Active Chess"))
                    .hasPathSatisfying("$.[0].status", value -> value.assertThat().isEqualTo("ACTIVE"));
        }
    }

    @Nested
    @DisplayName("GET /api/games/{gameId}")
    class GetGameByIdTests {

        @Test
        @DisplayName("with valid id returns game")
        void withValidId_returnsGame() {
            Game game = createTestGame("game-123", "Chess");

            when(gameRepository.findById(GameId.of("game-123"))).thenReturn(Optional.of(game));

            assertThat(mockMvc.get()
                    .uri("/api/games/game-123"))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.gameId", value -> value.assertThat().isEqualTo("game-123"))
                    .hasPathSatisfying("$.name", value -> value.assertThat().isEqualTo("Chess"))
                    .hasPathSatisfying("$.description", value -> value.assertThat().isEqualTo("A test game description"));
        }

        @Test
        @DisplayName("with non-existing id returns 404")
        void withNonExistingId_returns404() {
            when(gameRepository.findById(GameId.of("non-existing"))).thenReturn(Optional.empty());

            assertThat(mockMvc.get()
                    .uri("/api/games/non-existing"))
                    .hasStatus(NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("POST /api/games/{gameId}/heartbeat")
    class UpdateHeartbeatTests {

        @Test
        @DisplayName("with valid game returns ok")
        void withValidGame_returnsOk() {
            Game game = createTestGame("game-123", "Chess");

            when(gameRepository.findById(GameId.of("game-123"))).thenReturn(Optional.of(game));
            when(gameRepository.save(any(Game.class))).thenReturn(game);

            assertThat(mockMvc.post()
                    .uri("/api/games/game-123/heartbeat")
                    .with(adminJwt()))
                    .hasStatus(OK);
        }

        @Test
        @DisplayName("with non-existing game returns 404")
        void withNonExistingGame_returns404() {
            when(gameRepository.findById(GameId.of("non-existing"))).thenReturn(Optional.empty());

            assertThat(mockMvc.post()
                    .uri("/api/games/non-existing/heartbeat")
                    .with(adminJwt()))
                    .hasStatus(NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("POST /api/games/{gameId}/deactivate")
    class DeactivateGameTests {

        @Test
        @DisplayName("with valid game returns ok")
        void withValidGame_returnsOk() {
            Game game = createTestGame("game-123", "Chess");

            when(gameRepository.findById(GameId.of("game-123"))).thenReturn(Optional.of(game));
            when(gameRepository.save(any(Game.class))).thenReturn(game);

            assertThat(mockMvc.post()
                    .uri("/api/games/game-123/deactivate")
                    .with(adminJwt()))
                    .hasStatus(OK);
        }

        @Test
        @DisplayName("with non-existing game returns 404")
        void withNonExistingGame_returns404() {
            when(gameRepository.findById(GameId.of("non-existing"))).thenReturn(Optional.empty());

            assertThat(mockMvc.post()
                    .uri("/api/games/non-existing/deactivate")
                    .with(adminJwt()))
                    .hasStatus(NOT_FOUND);
        }
    }
}
