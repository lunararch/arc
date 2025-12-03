package be.kdg.ip3.arc.profile;

import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileId;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import be.kdg.ip3.arc.profile.exceptions.ProfileNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProfileService")
class ProfileServiceSociableTest {

    private static final String TEST_USER_ID = "test-user-123";
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_FIRST_NAME = "Test";
    private static final String TEST_LAST_NAME = "User";
    @Mock
    ProfileRepository profileRepository;
    ProfileService profileService;
    @Captor
    ArgumentCaptor<Profile> profileCaptor;

    @BeforeEach
    void setUp() {
        profileService = new ProfileService(profileRepository);
        setupSecurityContext();
    }

    private void setupSecurityContext() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(TEST_USER_ID)
                .claim("preferred_username", TEST_USERNAME)
                .claim("email", TEST_EMAIL)
                .claim("given_name", TEST_FIRST_NAME)
                .claim("family_name", TEST_LAST_NAME)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(jwt);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    private Profile createTestProfile(String profileId, String keycloakId, String username) {
        return new Profile(
                ProfileId.of(profileId),
                keycloakId,
                username,
                username + "@example.com",
                "Display Name",
                "First",
                "Last",
                "https://example.com/avatar.png",
                "Test bio",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Nested
    @DisplayName("getProfileById")
    class GetProfileByIdTests {

        @Test
        @DisplayName("with valid profile id returns profile")
        void withValidProfileId_returnsProfile() {
            Profile profile = createTestProfile("profile-123", "keycloak-123", "testuser");

            when(profileRepository.findById("profile-123")).thenReturn(Optional.of(profile));

            Profile result = profileService.getProfileById("profile-123");

            assertThat(result).isEqualTo(profile);
            assertThat(result.getId().id()).isEqualTo("profile-123");
        }

        @Test
        @DisplayName("with keycloak id returns profile")
        void withKeycloakId_returnsProfile() {
            Profile profile = createTestProfile("profile-123", "keycloak-123", "testuser");

            when(profileRepository.findById("keycloak-123")).thenReturn(Optional.empty());
            when(profileRepository.findByKeycloakId("keycloak-123")).thenReturn(Optional.of(profile));

            Profile result = profileService.getProfileById("keycloak-123");

            assertThat(result).isEqualTo(profile);
        }

        @Test
        @DisplayName("when profile not found throws exception")
        void whenProfileNotFound_throwsException() {
            when(profileRepository.findById("non-existent")).thenReturn(Optional.empty());
            when(profileRepository.findByKeycloakId("non-existent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> profileService.getProfileById("non-existent"))
                    .isInstanceOf(ProfileNotFoundException.class)
                    .hasMessageContaining("non-existent");
        }
    }

    @Nested
    @DisplayName("getProfileByUsername")
    class GetProfileByUsernameTests {

        @Test
        @DisplayName("with valid username returns profile")
        void withValidUsername_returnsProfile() {
            Profile profile = createTestProfile("profile-123", "keycloak-123", "testuser");

            when(profileRepository.findByUsername("testuser")).thenReturn(Optional.of(profile));

            Profile result = profileService.getProfileByUsername("testuser");

            assertThat(result).isEqualTo(profile);
            assertThat(result.getUsername()).isEqualTo("testuser");
        }

        @Test
        @DisplayName("when username not found throws exception")
        void whenUsernameNotFound_throwsException() {
            when(profileRepository.findByUsername("unknown")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> profileService.getProfileByUsername("unknown"))
                    .isInstanceOf(ProfileNotFoundException.class)
                    .hasMessageContaining("unknown");
        }
    }

    @Nested
    @DisplayName("searchUsers")
    class SearchUsersTests {

        @Test
        @DisplayName("returns matching profiles excluding current user")
        void returnsMatchingProfilesExcludingCurrentUser() {
            Profile profile1 = createTestProfile("profile-1", "keycloak-1", "johndoe");
            Profile profile2 = createTestProfile("profile-2", "keycloak-2", "johnsmith");
            List<Profile> profiles = List.of(profile1, profile2);

            when(profileRepository.searchByUsernameExcludingUser("john", TEST_USERNAME, 10))
                    .thenReturn(profiles);

            List<Profile> result = profileService.searchUsers("john", 10);

            assertThat(result).hasSize(2);
            assertThat(result).extracting(Profile::getUsername)
                    .containsExactly("johndoe", "johnsmith");

            verify(profileRepository).searchByUsernameExcludingUser("john", TEST_USERNAME, 10);
        }

        @Test
        @DisplayName("with no matches returns empty list")
        void withNoMatches_returnsEmptyList() {
            when(profileRepository.searchByUsernameExcludingUser("xyz", TEST_USERNAME, 10))
                    .thenReturn(List.of());

            List<Profile> result = profileService.searchUsers("xyz", 10);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("respects limit parameter")
        void respectsLimitParameter() {
            Profile profile = createTestProfile("profile-1", "keycloak-1", "johndoe");

            when(profileRepository.searchByUsernameExcludingUser("john", TEST_USERNAME, 5))
                    .thenReturn(List.of(profile));

            profileService.searchUsers("john", 5);

            verify(profileRepository).searchByUsernameExcludingUser("john", TEST_USERNAME, 5);
        }
    }

    @Nested
    @DisplayName("getCurrentProfile")
    class GetCurrentProfileTests {

        @Test
        @DisplayName("with existing profile returns it")
        void withExistingProfile_returnsIt() {
            Profile existingProfile = createTestProfile("profile-123", TEST_USER_ID, TEST_USERNAME);

            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingProfile));

            Profile result = profileService.getCurrentProfile();

            assertThat(result).isEqualTo(existingProfile);
            verify(profileRepository, never()).save(any());
        }

        @Test
        @DisplayName("when profile not found creates new profile from token")
        void whenProfileNotFound_createsNewProfileFromToken() {
            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());
            when(profileRepository.save(any(Profile.class))).thenAnswer(inv -> inv.getArgument(0));

            Profile result = profileService.getCurrentProfile();

            assertThat(result).isNotNull();
            assertThat(result.getUsername()).isEqualTo(TEST_USERNAME);
            assertThat(result.getKeycloakId()).isEqualTo(TEST_USER_ID);
            assertThat(result.getEmail()).isEqualTo(TEST_EMAIL);
            assertThat(result.getFirstName()).isEqualTo(TEST_FIRST_NAME);
            assertThat(result.getLastName()).isEqualTo(TEST_LAST_NAME);
            assertThat(result.getDisplayName()).isEqualTo(TEST_FIRST_NAME);

            verify(profileRepository).save(profileCaptor.capture());
            Profile savedProfile = profileCaptor.getValue();
            assertThat(savedProfile.getUsername()).isEqualTo(TEST_USERNAME);
        }

        @Test
        @DisplayName("when first name is null uses username as display name")
        void whenFirstNameIsNull_usesUsernameAsDisplayName() {
            Jwt jwt = Jwt.withTokenValue("token")
                    .header("alg", "RS256")
                    .subject(TEST_USER_ID)
                    .claim("preferred_username", TEST_USERNAME)
                    .claim("email", TEST_EMAIL)
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .build();

            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn(jwt);
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            SecurityContextHolder.setContext(securityContext);

            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());
            when(profileRepository.save(any(Profile.class))).thenAnswer(inv -> inv.getArgument(0));

            Profile result = profileService.getCurrentProfile();

            assertThat(result.getDisplayName()).isEqualTo(TEST_USERNAME);
        }
    }

    @Nested
    @DisplayName("updateCurrentProfile")
    class UpdateCurrentProfileTests {

        @Test
        @DisplayName("with valid updates updates profile")
        void withValidUpdates_updatesProfile() {
            Profile existingProfile = createTestProfile("profile-123", TEST_USER_ID, TEST_USERNAME);

            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingProfile));
            when(profileRepository.save(any(Profile.class))).thenAnswer(inv -> inv.getArgument(0));

            Profile result = profileService.updateCurrentProfile(
                    "New Display Name",
                    "https://new-avatar.com/img.png",
                    "Updated bio"
            );

            assertThat(result.getDisplayName()).isEqualTo("New Display Name");
            assertThat(result.getAvatarUrl()).isEqualTo("https://new-avatar.com/img.png");
            assertThat(result.getBio()).isEqualTo("Updated bio");

            verify(profileRepository).save(any(Profile.class));
        }

        @Test
        @DisplayName("with only display name updates only display name")
        void withOnlyDisplayName_updatesOnlyDisplayName() {
            Profile existingProfile = createTestProfile("profile-123", TEST_USER_ID, TEST_USERNAME);
            String originalAvatarUrl = existingProfile.getAvatarUrl();
            String originalBio = existingProfile.getBio();

            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingProfile));
            when(profileRepository.save(any(Profile.class))).thenAnswer(inv -> inv.getArgument(0));

            Profile result = profileService.updateCurrentProfile("New Name", null, null);

            assertThat(result.getDisplayName()).isEqualTo("New Name");
            assertThat(result.getAvatarUrl()).isEqualTo(originalAvatarUrl);
            assertThat(result.getBio()).isEqualTo(originalBio);
        }

        @Test
        @DisplayName("with only avatar url updates only avatar")
        void withOnlyAvatarUrl_updatesOnlyAvatar() {
            Profile existingProfile = createTestProfile("profile-123", TEST_USER_ID, TEST_USERNAME);
            String originalDisplayName = existingProfile.getDisplayName();
            String originalBio = existingProfile.getBio();

            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingProfile));
            when(profileRepository.save(any(Profile.class))).thenAnswer(inv -> inv.getArgument(0));

            Profile result = profileService.updateCurrentProfile(null, "https://new-avatar.com", null);

            assertThat(result.getDisplayName()).isEqualTo(originalDisplayName);
            assertThat(result.getAvatarUrl()).isEqualTo("https://new-avatar.com");
            assertThat(result.getBio()).isEqualTo(originalBio);
        }

        @Test
        @DisplayName("with only bio updates only bio")
        void withOnlyBio_updatesOnlyBio() {
            Profile existingProfile = createTestProfile("profile-123", TEST_USER_ID, TEST_USERNAME);
            String originalDisplayName = existingProfile.getDisplayName();
            String originalAvatarUrl = existingProfile.getAvatarUrl();

            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingProfile));
            when(profileRepository.save(any(Profile.class))).thenAnswer(inv -> inv.getArgument(0));

            Profile result = profileService.updateCurrentProfile(null, null, "New bio content");

            assertThat(result.getDisplayName()).isEqualTo(originalDisplayName);
            assertThat(result.getAvatarUrl()).isEqualTo(originalAvatarUrl);
            assertThat(result.getBio()).isEqualTo("New bio content");
        }

        @Test
        @DisplayName("when profile not found throws exception")
        void whenProfileNotFound_throwsException() {
            when(profileRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> profileService.updateCurrentProfile("Name", null, null))
                    .isInstanceOf(ProfileNotFoundException.class)
                    .hasMessageContaining(TEST_USERNAME);

            verify(profileRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Security Context")
    class SecurityContextTests {

        @Test
        @DisplayName("when no authentication throws runtime exception")
        void whenNoAuthentication_throwsRuntimeException() {
            SecurityContextHolder.clearContext();

            assertThatThrownBy(() -> profileService.getCurrentProfile())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("No authenticated user found");
        }

        @Test
        @DisplayName("when authentication is not JWT throws runtime exception")
        void whenAuthenticationIsNotJwt_throwsRuntimeException() {
            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn("not-a-jwt");

            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            SecurityContextHolder.setContext(securityContext);

            assertThatThrownBy(() -> profileService.getCurrentProfile())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("No authenticated user found");
        }

        @Test
        @DisplayName("when username not in token throws runtime exception")
        void whenUsernameNotInToken_throwsRuntimeException() {
            Jwt jwt = Jwt.withTokenValue("token")
                    .header("alg", "RS256")
                    .subject(TEST_USER_ID)
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .build();

            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn(jwt);
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            SecurityContextHolder.setContext(securityContext);

            assertThatThrownBy(() -> profileService.getCurrentProfile())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Username not found in token");
        }
    }
}
