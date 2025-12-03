package be.kdg.ip3.arc.profile;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.profile.api.dto.UpdateProfileRequest;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileId;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@SpringBootTest
@DisplayName("ProfileController")
class ProfileControllerTest {

    private static final String TEST_USER_ID = "test-user-123";
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMAIL = "testuser@example.com";
    @Autowired
    MockMvcTester mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    ProfileService profileService;

    private JwtRequestPostProcessor playerJwt() {
        return jwt()
                .jwt(j -> j.subject(TEST_USER_ID)
                        .claim("preferred_username", TEST_USERNAME)
                        .claim("email", TEST_EMAIL))
                .authorities(new SimpleGrantedAuthority("ROLE_player"));
    }

    private Profile createTestProfile(String profileId, String keycloakId, String username) {
        return new Profile(
                ProfileId.of(profileId),
                keycloakId,
                username,
                username + "@example.com",
                "Display Name",
                "John",
                "Doe",
                "http://example.com/avatar.png",
                "A test bio",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Nested
    @DisplayName("GET /api/profile/me")
    class GetCurrentUserProfileTests {

        @Test
        @DisplayName("with existing profile returns profile")
        void withExistingProfile_returnsProfile() {
            Profile profile = createTestProfile("profile-123", TEST_USER_ID, TEST_USERNAME);

            when(profileService.getCurrentProfile()).thenReturn(profile);

            assertThat(mockMvc.get()
                    .uri("/api/profile/me")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.id", value -> value.assertThat().isEqualTo("profile-123"))
                    .hasPathSatisfying("$.username", value -> value.assertThat().isEqualTo(TEST_USERNAME))
                    .hasPathSatisfying("$.displayName", value -> value.assertThat().isEqualTo("Display Name"));
        }

        @Test
        @DisplayName("with no authentication returns 401")
        void withNoAuthentication_returns401() {
            assertThat(mockMvc.get().uri("/api/profile/me"))
                    .hasStatus(UNAUTHORIZED);
        }
    }

    @Nested
    @DisplayName("PUT /api/profile/me")
    class UpdateCurrentUserProfileTests {

        @Test
        @DisplayName("with valid request updates profile")
        void withValidRequest_updatesProfile() throws Exception {
            Profile updatedProfile = new Profile(
                    ProfileId.of("profile-123"),
                    TEST_USER_ID,
                    TEST_USERNAME,
                    TEST_EMAIL,
                    "New Display Name",
                    "John",
                    "Doe",
                    "http://example.com/new-avatar.png",
                    "Updated bio",
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            UpdateProfileRequest request = new UpdateProfileRequest("New Display Name", "http://example.com/new-avatar.png", "Updated bio");

            when(profileService.updateCurrentProfile("New Display Name", "http://example.com/new-avatar.png", "Updated bio"))
                    .thenReturn(updatedProfile);

            assertThat(mockMvc.put()
                    .uri("/api/profile/me")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.displayName", value -> value.assertThat().isEqualTo("New Display Name"))
                    .hasPathSatisfying("$.bio", value -> value.assertThat().isEqualTo("Updated bio"));
        }
    }

    @Nested
    @DisplayName("GET /api/profile/{id}")
    class GetProfileByIdTests {

        @Test
        @DisplayName("with valid profile id returns profile")
        void withValidProfileId_returnsProfile() {
            Profile profile = createTestProfile("profile-456", "other-user-id", "otheruser");

            when(profileService.getProfileById("profile-456")).thenReturn(profile);

            assertThat(mockMvc.get()
                    .uri("/api/profile/profile-456")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.id", value -> value.assertThat().isEqualTo("profile-456"))
                    .hasPathSatisfying("$.username", value -> value.assertThat().isEqualTo("otheruser"));
        }
    }

    @Nested
    @DisplayName("GET /api/profile/search")
    class SearchUsersTests {

        @Test
        @DisplayName("with query returns matching profiles")
        void withQuery_returnsMatchingProfiles() {
            Profile profile1 = createTestProfile("profile-1", "user-1", "john");
            Profile profile2 = createTestProfile("profile-2", "user-2", "johnny");

            when(profileService.searchUsers("john", 10)).thenReturn(List.of(profile1, profile2));

            assertThat(mockMvc.get()
                    .uri("/api/profile/search?query=john")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].username", value -> value.assertThat().isEqualTo("john"))
                    .hasPathSatisfying("$.[1].username", value -> value.assertThat().isEqualTo("johnny"));
        }

        @Test
        @DisplayName("with custom limit respects limit")
        void withCustomLimit_respectsLimit() {
            Profile profile = createTestProfile("profile-1", "user-1", "john");

            when(profileService.searchUsers("john", 5)).thenReturn(List.of(profile));

            assertThat(mockMvc.get()
                    .uri("/api/profile/search?query=john&limit=5")
                    .with(playerJwt()))
                    .hasStatus(OK);
        }

        @Test
        @DisplayName("with no results returns empty list")
        void withNoResults_returnsEmptyList() {
            when(profileService.searchUsers(anyString(), anyInt())).thenReturn(List.of());

            assertThat(mockMvc.get()
                    .uri("/api/profile/search?query=xyz123")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .extractingPath("$")
                    .asArray()
                    .isEmpty();
        }
    }
}
