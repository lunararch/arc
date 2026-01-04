package be.kdg.ip3.arc.profile;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.profile.api.dto.UpdateProfileRequest;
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
@DisplayName("Profile Controller Integration Tests")
class ProfileControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProfileRepository profileRepository;

    private Profile testProfile;
    private Profile otherProfile;
    private static final String TEST_KEYCLOAK_ID = "test-keycloak-id-profile";
    private static final String TEST_USERNAME = "profiletestuser";
    private static final String OTHER_KEYCLOAK_ID = "other-keycloak-id-profile";
    private static final String OTHER_USERNAME = "otherprofileuser";

    @BeforeEach
    void setUp() {
        testProfile = aProfile()
                .withKeycloakId(TEST_KEYCLOAK_ID)
                .withUsername(TEST_USERNAME)
                .withEmail("profile@example.com")
                .withDisplayName("Test Profile User")
                .withFirstName("Test")
                .withLastName("User")
                .withBio("A test user bio")
                .withAvatarUrl("https://example.com/avatar.jpg")
                .build();
        testProfile = profileRepository.save(testProfile);

        otherProfile = aProfile()
                .withKeycloakId(OTHER_KEYCLOAK_ID)
                .withUsername(OTHER_USERNAME)
                .withEmail("other@example.com")
                .withDisplayName("Other Profile User")
                .build();
        otherProfile = profileRepository.save(otherProfile);
    }

    @Nested
    @DisplayName("GET /api/profile/me - Get Current Profile")
    class GetCurrentProfile {

        @Test
        @DisplayName("should return current user's profile")
        void shouldReturnCurrentUserProfile() throws Exception {
            mockMvc.perform(get("/api/profile/me")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(TEST_USERNAME))
                    .andExpect(jsonPath("$.email").value("profile@example.com"))
                    .andExpect(jsonPath("$.displayName").value("Test Profile User"))
                    .andExpect(jsonPath("$.firstName").value("Test"))
                    .andExpect(jsonPath("$.lastName").value("User"))
                    .andExpect(jsonPath("$.bio").value("A test user bio"))
                    .andExpect(jsonPath("$.avatarUrl").value("https://example.com/avatar.jpg"));
        }

        @Test
        @DisplayName("should create profile if not exists")
        void shouldCreateProfileIfNotExists() throws Exception {
            String newKeycloakId = "new-keycloak-id";
            String newUsername = "newuser";

            mockMvc.perform(get("/api/profile/me")
                            .with(playerJwtWithFullProfile(newKeycloakId, newUsername, 
                                    "new@example.com", "New", "User")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(newUsername));
        }

        @Test
        @DisplayName("should reject request without authentication")
        void shouldRejectWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/api/profile/me"))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /api/profile/{profileId} - Get Profile By ID")
    class GetProfileById {

        @Test
        @DisplayName("should return profile by ID")
        void shouldReturnProfileById() throws Exception {
            mockMvc.perform(get("/api/profile/{profileId}", testProfile.getId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(TEST_USERNAME))
                    .andExpect(jsonPath("$.displayName").value("Test Profile User"));
        }

        @Test
        @DisplayName("should return other user's profile by ID")
        void shouldReturnOtherUserProfileById() throws Exception {
            mockMvc.perform(get("/api/profile/{profileId}", otherProfile.getId().id())
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(OTHER_USERNAME));
        }

        @Test
        @DisplayName("should return 404 for non-existent profile")
        void shouldReturn404ForNonExistentProfile() throws Exception {
            mockMvc.perform(get("/api/profile/{profileId}", "non-existent-id")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/profile/user/{username} - Get Profile By Username")
    class GetProfileByUsername {

        @Test
        @DisplayName("should return profile by username")
        void shouldReturnProfileByUsername() throws Exception {
            mockMvc.perform(get("/api/profile/user/{username}", TEST_USERNAME)
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(TEST_USERNAME))
                    .andExpect(jsonPath("$.displayName").value("Test Profile User"));
        }

        @Test
        @DisplayName("should return 404 for non-existent username")
        void shouldReturn404ForNonExistentUsername() throws Exception {
            mockMvc.perform(get("/api/profile/user/{username}", "nonexistentuser")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/profile/me - Update Current Profile")
    class UpdateCurrentProfile {

        @Test
        @DisplayName("should update current user's display name")
        void shouldUpdateDisplayName() throws Exception {
            UpdateProfileRequest request = new UpdateProfileRequest(
                    "Updated Display Name",
                    null,
                    null
            );

            mockMvc.perform(put("/api/profile/me")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.displayName").value("Updated Display Name"));
        }

        @Test
        @DisplayName("should update current user's bio")
        void shouldUpdateBio() throws Exception {
            UpdateProfileRequest request = new UpdateProfileRequest(
                    null,
                    null,
                    "This is my updated bio"
            );

            mockMvc.perform(put("/api/profile/me")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.bio").value("This is my updated bio"));
        }

        @Test
        @DisplayName("should update current user's avatar URL")
        void shouldUpdateAvatarUrl() throws Exception {
            UpdateProfileRequest request = new UpdateProfileRequest(
                    null,
                    "https://example.com/new-avatar.jpg",
                    null
            );

            mockMvc.perform(put("/api/profile/me")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.avatarUrl").value("https://example.com/new-avatar.jpg"));
        }

        @Test
        @DisplayName("should update multiple fields at once")
        void shouldUpdateMultipleFields() throws Exception {
            UpdateProfileRequest request = new UpdateProfileRequest(
                    "New Display Name",
                    "https://example.com/newest-avatar.jpg",
                    "New bio content"
            );

            mockMvc.perform(put("/api/profile/me")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.displayName").value("New Display Name"))
                    .andExpect(jsonPath("$.bio").value("New bio content"))
                    .andExpect(jsonPath("$.avatarUrl").value("https://example.com/newest-avatar.jpg"));
        }
    }

    @Nested
    @DisplayName("GET /api/profile/search - Search Profiles")
    class SearchProfiles {

        @Test
        @DisplayName("should search profiles by username")
        void shouldSearchProfilesByUsername() throws Exception {
            mockMvc.perform(get("/api/profile/search")
                            .param("query", OTHER_USERNAME)
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                    .andExpect(jsonPath("$[0].username").value(OTHER_USERNAME));
        }

        @Test
        @DisplayName("should return empty list for no matches")
        void shouldReturnEmptyListForNoMatches() throws Exception {
            mockMvc.perform(get("/api/profile/search")
                            .param("query", "nonexistentuser123456")
                            .with(playerJwt(TEST_KEYCLOAK_ID, TEST_USERNAME)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("Security Tests")
    class SecurityTests {

        @Test
        @DisplayName("should reject all requests without authentication")
        void shouldRejectWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/api/profile/me"))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/api/profile/{profileId}", testProfile.getId().id()))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/api/profile/user/{username}", TEST_USERNAME))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(put("/api/profile/me")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }
    }
}
