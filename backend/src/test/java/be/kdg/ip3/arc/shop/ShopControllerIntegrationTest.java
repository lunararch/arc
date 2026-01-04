package be.kdg.ip3.arc.shop;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import be.kdg.ip3.arc.shop.domain.GamePurchaseRepository;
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

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static be.kdg.ip3.arc.testutil.TestJwtHelper.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@Transactional
@ActiveProfiles("test")
@DisplayName("Shop Controller Integration Tests")
class ShopControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private GamePurchaseRepository purchaseRepository;

    private Game activeGame;
    private Game inactiveGame;
    private Profile testProfile;
    private static final String TEST_KEYCLOAK_ID = "test-keycloak-id-shop";
    private static final String TEST_USERNAME = "shoptestuser";

    @BeforeEach
    void setUp() {
        activeGame = aGame()
                .withName("Active Shop Game")
                .withDescription("An active game for shop testing")
                .withPrice(new BigDecimal("14.99"))
                .withCurrency("EUR")
                .build();
        activeGame.updateHeartbeat();
        activeGame = gameRepository.save(activeGame);

        inactiveGame = aGame()
                .withName("Inactive Shop Game")
                .withDescription("An inactive game for shop testing")
                .withPrice(new BigDecimal("9.99"))
                .withCurrency("EUR")
                .build();
        inactiveGame.deactivate();
        inactiveGame = gameRepository.save(inactiveGame);

        testProfile = aProfile()
                .withKeycloakId(TEST_KEYCLOAK_ID)
                .withUsername(TEST_USERNAME)
                .withEmail("shop@example.com")
                .build();
        testProfile = profileRepository.save(testProfile);
    }

    @Nested
    @DisplayName("GET /api/shop/games - Get Shop Games")
    class GetShopGames {

        @Test
        @DisplayName("should return all active games in shop")
        void shouldReturnAllActiveGamesInShop() throws Exception {
            mockMvc.perform(get("/api/shop/games")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                    .andExpect(jsonPath("$[?(@.name == 'Active Shop Game')]").exists());
        }
    }

    @Nested
    @DisplayName("POST /api/shop/checkout/{gameId} - Create Checkout Session")
    class CreateCheckoutSession {

        @Test
        @DisplayName("should return error when Stripe is not configured")
        void shouldReturnErrorWhenStripeNotConfigured() throws Exception {
            mockMvc.perform(post("/api/shop/checkout/{gameId}", activeGame.getGameId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().is5xxServerError());
        }
    }

    @Nested
    @DisplayName("Security Tests")
    class SecurityTests {

        @Test
        @DisplayName("should reject all requests without authentication")
        void shouldRejectWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/api/shop/games"))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/api/shop/owned"))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/api/shop/games/{gameId}/owned", activeGame.getGameId().id()))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(post("/api/shop/checkout/{gameId}", activeGame.getGameId().id()))
                    .andExpect(status().isUnauthorized());
        }
    }
}
