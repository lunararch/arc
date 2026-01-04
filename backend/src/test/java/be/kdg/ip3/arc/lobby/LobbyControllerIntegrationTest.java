package be.kdg.ip3.arc.lobby;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.lobby.api.dto.CreateLobbyRequest;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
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
@DisplayName("Lobby Controller Integration Tests")
class LobbyControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private ProfileRepository profileRepository;

    private Game testGame;
    private Profile testProfile;
    private static final String TEST_KEYCLOAK_ID = "test-keycloak-id-123";
    private static final String TEST_USERNAME = "testuser";

    @BeforeEach
    void setUp() {
        testGame = aGame()
                .withName("Integration Test Game")
                .withDescription("A game for integration testing")
                .withPrice(new BigDecimal("9.99"))
                .withCurrency("EUR")
                .build();
        testGame = gameRepository.save(testGame);

        testProfile = aProfile()
                .withKeycloakId(TEST_KEYCLOAK_ID)
                .withUsername(TEST_USERNAME)
                .withEmail("test@example.com")
                .build();
        testProfile = profileRepository.save(testProfile);
    }

    @Nested
    @DisplayName("POST /api/lobby - Create Lobby")
    class CreateLobby {

        @Test
        @DisplayName("should create lobby successfully with valid request")
        void shouldCreateLobbySuccessfully() throws Exception {
            CreateLobbyRequest request = new CreateLobbyRequest(
                    testGame.getGameId().id(),
                    "My Test Lobby",
                    2,
                    4
            );

            mockMvc.perform(post("/api/lobby")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name").value("My Test Lobby"))
                    .andExpect(jsonPath("$.gameId").value(testGame.getGameId().id()))
                    .andExpect(jsonPath("$.hostUserId").value(testProfile.getId().id()))
                    .andExpect(jsonPath("$.minPlayers").value(2))
                    .andExpect(jsonPath("$.maxPlayers").value(4))
                    .andExpect(jsonPath("$.status").value("WAITING"))
                    .andExpect(jsonPath("$.participantIds", hasSize(1)))
                    .andExpect(jsonPath("$.participantIds[0]").value(testProfile.getId().id()));
        }

        @Test
        @DisplayName("should reject request without authentication")
        void shouldRejectWithoutAuthentication() throws Exception {
            CreateLobbyRequest request = new CreateLobbyRequest(
                    testGame.getGameId().id(),
                    "Test Lobby",
                    2,
                    4
            );

            mockMvc.perform(post("/api/lobby")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should reject invalid request with blank name")
        void shouldRejectInvalidRequest() throws Exception {
            CreateLobbyRequest request = new CreateLobbyRequest(
                    testGame.getGameId().id(),
                    "",
                    2,
                    4
            );

            mockMvc.perform(post("/api/lobby")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/lobby/{lobbyId}/join - Join Lobby")
    class JoinLobby {

        @Test
        @DisplayName("should join existing lobby successfully")
        void shouldJoinLobbySuccessfully() throws Exception {
            // Given
            Profile hostProfile = aProfile()
                    .withKeycloakId("host-keycloak-id")
                    .withUsername("hostuser")
                    .build();
            hostProfile = profileRepository.save(hostProfile);

            Lobby lobby = new Lobby(
                    testGame.getGameId(),
                    hostProfile.getId(),
                    "Join Test Lobby",
                    2,
                    4
            );
            lobby = lobbyRepository.save(lobby);

            // When/Then
            mockMvc.perform(post("/api/lobby/{lobbyId}/join", lobby.getLobbyId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.participantIds", hasSize(2)))
                    .andExpect(jsonPath("$.participantIds", hasItem(testProfile.getId().id())));
        }

        @Test
        @DisplayName("should return 404 for non-existent lobby")
        void shouldReturn404ForNonExistentLobby() throws Exception {
            mockMvc.perform(post("/api/lobby/{lobbyId}/join", "non-existent-id")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/lobby/{lobbyId}/leave - Leave Lobby")
    class LeaveLobby {

        @Test
        @DisplayName("should leave lobby successfully")
        void shouldLeaveLobbySuccessfully() throws Exception {
            // Given
            Lobby lobby = new Lobby(
                    testGame.getGameId(),
                    testProfile.getId(),
                    "Leave Test Lobby",
                    2,
                    4
            );

            Profile otherProfile = aProfile()
                    .withKeycloakId("other-keycloak-id")
                    .withUsername("otheruser")
                    .build();
            otherProfile = profileRepository.save(otherProfile);
            lobby.addParticipant(otherProfile.getId());
            lobby = lobbyRepository.save(lobby);

            // When/Then
            mockMvc.perform(put("/api/lobby/{lobbyId}/leave", lobby.getLobbyId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.participantIds", not(hasItem(testProfile.getId().id()))));
        }
    }

    @Nested
    @DisplayName("GET /api/lobby/game/{gameId} - Get Lobbies For Game")
    class GetLobbiesForGame {

        @Test
        @DisplayName("should return lobbies for game")
        void shouldReturnLobbiesForGame() throws Exception {
            // Given
            Lobby lobby1 = new Lobby(testGame.getGameId(), testProfile.getId(), "Lobby 1", 2, 4);
            Lobby lobby2 = new Lobby(testGame.getGameId(), testProfile.getId(), "Lobby 2", 2, 4);
            lobbyRepository.save(lobby1);
            lobbyRepository.save(lobby2);

            // When/Then
            mockMvc.perform(get("/api/lobby/game/{gameId}", testGame.getGameId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)));
        }

        @Test
        @DisplayName("should filter by status")
        void shouldFilterByStatus() throws Exception {
            // Given
            Lobby waitingLobby = new Lobby(testGame.getGameId(), testProfile.getId(), "Waiting Lobby", 2, 2);
            
            Profile otherProfile = aProfile()
                    .withKeycloakId("other-keycloak-id-2")
                    .withUsername("otheruser2")
                    .build();
            otherProfile = profileRepository.save(otherProfile);
            
            Lobby fullLobby = new Lobby(testGame.getGameId(), otherProfile.getId(), "Full Lobby", 2, 2);
            fullLobby.addParticipant(testProfile.getId());
            
            lobbyRepository.save(waitingLobby);
            lobbyRepository.save(fullLobby);

            // When/Then
            mockMvc.perform(get("/api/lobby/game/{gameId}", testGame.getGameId().id())
                            .param("status", "WAITING")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].name").value("Waiting Lobby"));
        }
    }

    @Nested
    @DisplayName("GET /api/lobby/{lobbyId} - Get Lobby By ID")
    class GetLobbyById {

        @Test
        @DisplayName("should return lobby by ID")
        void shouldReturnLobbyById() throws Exception {
            // Given
            Lobby lobby = new Lobby(testGame.getGameId(), testProfile.getId(), "Get Test Lobby", 2, 4);
            lobby = lobbyRepository.save(lobby);

            // When/Then
            mockMvc.perform(get("/api/lobby/{lobbyId}", lobby.getLobbyId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.lobbyId").value(lobby.getLobbyId().id()))
                    .andExpect(jsonPath("$.name").value("Get Test Lobby"));
        }

        @Test
        @DisplayName("should return 404 for non-existent lobby")
        void shouldReturn404ForNonExistentLobby() throws Exception {
            mockMvc.perform(get("/api/lobby/{lobbyId}", "non-existent-id")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/lobby/{lobbyId} - Delete Lobby")
    class DeleteLobby {

        @Test
        @DisplayName("should delete lobby as host")
        void shouldDeleteLobbyAsHost() throws Exception {
            // Given
            Lobby lobby = new Lobby(testGame.getGameId(), testProfile.getId(), "Delete Test Lobby", 2, 4);
            lobby = lobbyRepository.save(lobby);

            // When/Then
            mockMvc.perform(delete("/api/lobby/{lobbyId}", lobby.getLobbyId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isNoContent());
        }
    }

    @Nested
    @DisplayName("PUT /api/lobby/{lobbyId}/start - Start Game")
    class StartGame {

        @Test
        @DisplayName("should start game when conditions are met")
        void shouldStartGameWhenConditionsAreMet() throws Exception {
            // Given
            Lobby lobby = new Lobby(testGame.getGameId(), testProfile.getId(), "Start Test Lobby", 2, 4);
            
            Profile otherProfile = aProfile()
                    .withKeycloakId("other-keycloak-id-3")
                    .withUsername("otheruser3")
                    .build();
            otherProfile = profileRepository.save(otherProfile);
            
            lobby.addParticipant(otherProfile.getId());
            lobby.markPlayerReady(testProfile.getId(), true);
            lobby.markPlayerReady(otherProfile.getId(), true);
            lobby = lobbyRepository.save(lobby);

            // When/Then
            mockMvc.perform(put("/api/lobby/{lobbyId}/start", lobby.getLobbyId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        }
    }
}
