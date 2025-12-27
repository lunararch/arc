package be.kdg.ip3.arc.profile;

import be.kdg.ip3.arc.profile.domain.Profile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Profile Domain")
class ProfileDomainTest {

    @Nested
    @DisplayName("When creating a profile")
    class ProfileCreation {

        @Test
        @DisplayName("should create profile with valid parameters")
        void shouldCreateProfileWithValidParameters() {
            // When
            Profile profile = aProfile()
                    .withUsername("johndoe")
                    .withEmail("john@example.com")
                    .withDisplayName("John Doe")
                    .withFirstName("John")
                    .withLastName("Doe")
                    .build();

            // Then
            assertAll("profile creation",
                    () -> assertNotNull(profile.getId()),
                    () -> assertEquals("johndoe", profile.getUsername()),
                    () -> assertEquals("john@example.com", profile.getEmail()),
                    () -> assertEquals("John Doe", profile.getDisplayName()),
                    () -> assertEquals("John", profile.getFirstName()),
                    () -> assertEquals("Doe", profile.getLastName()),
                    () -> assertNotNull(profile.getCreatedAt()),
                    () -> assertNotNull(profile.getUpdatedAt())
            );
        }

        @Test
        @DisplayName("should have privacy settings enabled by default")
        void shouldHavePrivacySettingsEnabledByDefault() {
            // When
            Profile profile = aProfile().build();

            // Then
            assertTrue(profile.isBioPublic());
            assertTrue(profile.isStatisticsPublic());
            assertTrue(profile.isAchievementsPublic());
        }

        @Test
        @DisplayName("should allow null avatar URL")
        void shouldAllowNullAvatarUrl() {
            // When
            Profile profile = aProfile()
                    .withAvatarUrl(null)
                    .build();

            // Then
            assertNull(profile.getAvatarUrl());
        }

        @Test
        @DisplayName("should allow null bio")
        void shouldAllowNullBio() {
            // When
            Profile profile = aProfile()
                    .withBio(null)
                    .build();

            // Then
            assertNull(profile.getBio());
        }
    }

    @Nested
    @DisplayName("When updating display name")
    class DisplayNameUpdate {

        @Test
        @DisplayName("should update display name")
        void shouldUpdateDisplayName() {
            // Given
            Profile profile = aProfile()
                    .withDisplayName("Old Name")
                    .build();

            // When
            profile.updateDisplayName("New Name");

            // Then
            assertEquals("New Name", profile.getDisplayName());
        }

        @Test
        @DisplayName("should trim display name")
        void shouldTrimDisplayName() {
            // Given
            Profile profile = aProfile().build();

            // When
            profile.updateDisplayName("  Trimmed Name  ");

            // Then
            assertEquals("Trimmed Name", profile.getDisplayName());
        }

        @Test
        @DisplayName("should reject null display name")
        void shouldRejectNullDisplayName() {
            // Given
            Profile profile = aProfile().build();

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    profile.updateDisplayName(null));
        }

        @Test
        @DisplayName("should reject blank display name")
        void shouldRejectBlankDisplayName() {
            // Given
            Profile profile = aProfile().build();

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    profile.updateDisplayName("   "));
        }

        @Test
        @DisplayName("should reject display name exceeding max length")
        void shouldRejectDisplayNameExceedingMaxLength() {
            // Given
            Profile profile = aProfile().build();
            String longName = "A".repeat(51);

            // Then
            assertThrows(Exception.class, () ->
                    profile.updateDisplayName(longName));
        }
    }

    @Nested
    @DisplayName("When updating avatar URL")
    class AvatarUrlUpdate {

        @Test
        @DisplayName("should update avatar URL with valid HTTP URL")
        void shouldUpdateAvatarUrlWithValidHttpUrl() {
            // Given
            Profile profile = aProfile().build();

            // When
            profile.updateAvatarUrl("https://example.com/avatar.png");

            // Then
            assertEquals("https://example.com/avatar.png", profile.getAvatarUrl());
        }

        @Test
        @DisplayName("should reject invalid avatar URL")
        void shouldRejectInvalidAvatarUrl() {
            // Given
            Profile profile = aProfile().build();

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    profile.updateAvatarUrl("not-a-valid-url"));
        }

        @Test
        @DisplayName("should reject null avatar URL")
        void shouldRejectNullAvatarUrl() {
            // Given
            Profile profile = aProfile().build();

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    profile.updateAvatarUrl(null));
        }
    }

    @Nested
    @DisplayName("When updating bio")
    class BioUpdate {

        @Test
        @DisplayName("should update bio")
        void shouldUpdateBio() {
            // Given
            Profile profile = aProfile().build();

            // When
            profile.updateBio("I love playing board games!");

            // Then
            assertEquals("I love playing board games!", profile.getBio());
        }

        @Test
        @DisplayName("should trim bio")
        void shouldTrimBio() {
            // Given
            Profile profile = aProfile().build();

            // When
            profile.updateBio("  My bio  ");

            // Then
            assertEquals("My bio", profile.getBio());
        }

        @Test
        @DisplayName("should reject bio exceeding max length")
        void shouldRejectBioExceedingMaxLength() {
            // Given
            Profile profile = aProfile().build();
            String longBio = "A".repeat(501);

            // Then
            assertThrows(Exception.class, () ->
                    profile.updateBio(longBio));
        }
    }

    @Nested
    @DisplayName("When managing privacy settings")
    class PrivacySettings {

        @Test
        @DisplayName("should toggle bio visibility")
        void shouldToggleBioVisibility() {
            // Given
            Profile profile = aProfile().build();
            assertTrue(profile.isBioPublic());

            // When
            profile.makeBioPublic(false);

            // Then
            assertFalse(profile.isBioPublic());

            // When
            profile.makeBioPublic(true);

            // Then
            assertTrue(profile.isBioPublic());
        }

        @Test
        @DisplayName("should toggle statistics visibility")
        void shouldToggleStatisticsVisibility() {
            // Given
            Profile profile = aProfile().build();
            assertTrue(profile.isStatisticsPublic());

            // When
            profile.makeStatisticsPublic(false);

            // Then
            assertFalse(profile.isStatisticsPublic());
        }

        @Test
        @DisplayName("should toggle achievements visibility")
        void shouldToggleAchievementsVisibility() {
            // Given
            Profile profile = aProfile().build();
            assertTrue(profile.isAchievementsPublic());

            // When
            profile.makeAchievementsPublic(false);

            // Then
            assertFalse(profile.isAchievementsPublic());
        }
    }

    @Nested
    @DisplayName("Profile reconstruction")
    class ProfileReconstruction {

        @Test
        @DisplayName("should reconstruct profile from persisted data")
        void shouldReconstructProfileFromPersistedData() {
            // Given
            Profile original = aProfile()
                    .withUsername("testuser")
                    .withDisplayName("Test User")
                    .build();
            original.makeBioPublic(false);
            original.makeStatisticsPublic(false);

            // When
            Profile reconstructed = Profile.reconstruct(
                    original.getId(),
                    original.getKeycloakId(),
                    original.getUsername(),
                    original.getEmail(),
                    original.getDisplayName(),
                    original.getFirstName(),
                    original.getLastName(),
                    original.getAvatarUrl(),
                    original.getBio(),
                    original.getCreatedAt(),
                    original.getUpdatedAt(),
                    original.isBioPublic(),
                    original.isStatisticsPublic(),
                    original.isAchievementsPublic()
            );

            // Then
            assertEquals(original.getId(), reconstructed.getId());
            assertEquals(original.getUsername(), reconstructed.getUsername());
            assertEquals(original.getDisplayName(), reconstructed.getDisplayName());
            assertEquals(original.isBioPublic(), reconstructed.isBioPublic());
            assertEquals(original.isStatisticsPublic(), reconstructed.isStatisticsPublic());
        }
    }
}
