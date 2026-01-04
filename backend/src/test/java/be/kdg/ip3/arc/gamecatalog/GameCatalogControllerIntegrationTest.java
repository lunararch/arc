package be.kdg.ip3.arc.gamecatalog;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@Transactional
@ActiveProfiles("test")
@DisplayName("Game Catalog Controller Integration Tests")
class GameCatalogControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private ProfileRepository profileRepository;

    private Game activeGame;
    private Game offlineGame;
    private Profile testProfile;
    private static final String TEST_KEYCLOAK_ID = "test-keycloak-id-catalog";
    private static final String TEST_USERNAME = "catalogtestuser";

    @BeforeEach
    void setUp() {
        testProfile = aProfile()
                .withKeycloakId(TEST_KEYCLOAK_ID)
                .withUsername(TEST_USERNAME)
                .withEmail("catalog@example.com")
                .build();
        testProfile = profileRepository.save(testProfile);

        activeGame = aGame()
                .withName("Active Test Game")
                .withDescription("An active game for testing")
                .withPrice(new BigDecimal("14.99"))
                .withCurrency("EUR")
                .withGameUrl("http://localhost:8080/active-game")
                .withAchievementDefinitions(List.of(
                        new AchievementDefinition("FIRST_WIN", "First Victory", "Win your first game", 10),
                        new AchievementDefinition("CHAMPION", "Champion", "Win 10 games", 50)
                ))
                .build();
        activeGame.updateHeartbeat();
        activeGame = gameRepository.save(activeGame);

        offlineGame = aGame()
                .withName("Offline Test Game")
                .withDescription("An offline game for testing")
                .withPrice(new BigDecimal("9.99"))
                .withCurrency("EUR")
                .build();
        offlineGame.deactivate();
        offlineGame = gameRepository.save(offlineGame);
    }

    @Nested
    @DisplayName("GET /api/games - List All Games")
    class GetAllGames {

        @Test
        @DisplayName("should return all games")
        void shouldReturnAllGames() throws Exception {
            mockMvc.perform(get("/api/games"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                    .andExpect(jsonPath("$[*].name", hasItems("Active Test Game", "Offline Test Game")));
        }

        @Test
        @DisplayName("should include game details")
        void shouldIncludeGameDetails() throws Exception {
            mockMvc.perform(get("/api/games"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.name == 'Active Test Game')].description").value("An active game for testing"))
                    .andExpect(jsonPath("$[?(@.name == 'Active Test Game')].price").value(14.99))
                    .andExpect(jsonPath("$[?(@.name == 'Active Test Game')].currency").value("EUR"));
        }
    }

    @Nested
    @DisplayName("GET /api/games/active - List Active Games")
    class GetActiveGames {

        @Test
        @DisplayName("should return only online/active games")
        void shouldReturnOnlyActiveGames() throws Exception {
            mockMvc.perform(get("/api/games/active"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[*].name", hasItem("Active Test Game")))
                    .andExpect(jsonPath("$[*].name", not(hasItem("Offline Test Game"))));
        }
    }

    @Nested
    @DisplayName("GET /api/games/{gameId} - Get Game By ID")
    class GetGameById {

        @Test
        @DisplayName("should return game by ID")
        void shouldReturnGameById() throws Exception {
            mockMvc.perform(get("/api/games/{gameId}", activeGame.getGameId().id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(activeGame.getGameId().id()))
                    .andExpect(jsonPath("$.name").value("Active Test Game"))
                    .andExpect(jsonPath("$.description").value("An active game for testing"))
                    .andExpect(jsonPath("$.price").value(14.99))
                    .andExpect(jsonPath("$.currency").value("EUR"));
        }

        @Test
        @DisplayName("should return 404 for non-existent game")
        void shouldReturn404ForNonExistentGame() throws Exception {
            mockMvc.perform(get("/api/games/{gameId}", "non-existent-game-id"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Public Access Tests")
    class PublicAccessTests {

        @Test
        @DisplayName("GET /api/games should be publicly accessible")
        void getAllGamesShouldBePublic() throws Exception {
            mockMvc.perform(get("/api/games"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("GET /api/games/{gameId} should be publicly accessible")
        void getGameByIdShouldBePublic() throws Exception {
            mockMvc.perform(get("/api/games/{gameId}", activeGame.getGameId().id()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("GET /api/games/active should be publicly accessible")
        void getActiveGamesShouldBePublic() throws Exception {
            mockMvc.perform(get("/api/games/active"))
                    .andExpect(status().isOk());
        }
    }
}
