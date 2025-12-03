package be.kdg.ip3.arc.profile;

import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileId;
import be.kdg.ip3.arc.profile.exceptions.DisplayNameTooLongException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class ProfileDomainTest {

    @Test
    void createProfile_withValidParameters_createsSuccessfully() {
        ProfileId profileId = ProfileId.of("profile-123");
        LocalDateTime now = LocalDateTime.now();

        Profile profile = new Profile(
                profileId,
                "keycloak-123",
                "testuser",
                "test@example.com",
                "Test User",
                "Test",
                "User",
                "https://example.com/avatar.png",
                "Hello, I'm a test user!",
                now,
                now
        );

        assertThat(profile.getId()).isEqualTo(profileId);
        assertThat(profile.getKeycloakId()).isEqualTo("keycloak-123");
        assertThat(profile.getUsername()).isEqualTo("testuser");
        assertThat(profile.getEmail()).isEqualTo("test@example.com");
        assertThat(profile.getDisplayName()).isEqualTo("Test User");
        assertThat(profile.getFirstName()).isEqualTo("Test");
        assertThat(profile.getLastName()).isEqualTo("User");
        assertThat(profile.getAvatarUrl()).isEqualTo("https://example.com/avatar.png");
        assertThat(profile.getBio()).isEqualTo("Hello, I'm a test user!");
        assertThat(profile.getCreatedAt()).isEqualTo(now);
        assertThat(profile.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void updateDisplayName_withValidName_updatesSuccessfully() {
        Profile profile = createTestProfile();
        LocalDateTime oldUpdatedAt = profile.getUpdatedAt();

        profile.updateDisplayName("New Display Name");

        assertThat(profile.getDisplayName()).isEqualTo("New Display Name");
        assertThat(profile.getUpdatedAt()).isAfterOrEqualTo(oldUpdatedAt);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void updateDisplayName_withInvalidName_throwsException(String displayName) {
        Profile profile = createTestProfile();

        assertThatThrownBy(() -> profile.updateDisplayName(displayName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Display name cannot be empty");
    }

    @Test
    void updateDisplayName_withNameTooLong_throwsException() {
        Profile profile = createTestProfile();
        String longName = "A".repeat(51);

        assertThatThrownBy(() -> profile.updateDisplayName(longName))
                .isInstanceOf(DisplayNameTooLongException.class);
    }

    @Test
    void updateDisplayName_withMaxLength_succeeds() {
        Profile profile = createTestProfile();
        String maxLengthName = "A".repeat(50);

        assertThatCode(() -> profile.updateDisplayName(maxLengthName))
                .doesNotThrowAnyException();

        assertThat(profile.getDisplayName()).isEqualTo(maxLengthName);
    }

    @Test
    void updateAvatarUrl_withValidUrl_updatesSuccessfully() {
        Profile profile = createTestProfile();
        LocalDateTime oldUpdatedAt = profile.getUpdatedAt();

        profile.updateAvatarUrl("https://example.com/new-avatar.png");

        assertThat(profile.getAvatarUrl()).isEqualTo("https://example.com/new-avatar.png");
        assertThat(profile.getUpdatedAt()).isAfterOrEqualTo(oldUpdatedAt);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void updateAvatarUrl_withInvalidUrl_throwsException(String avatarUrl) {
        Profile profile = createTestProfile();

        assertThatThrownBy(() -> profile.updateAvatarUrl(avatarUrl))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Avatar URL cannot be empty");
    }

    @Test
    void updateBio_withValidBio_updatesSuccessfully() {
        Profile profile = createTestProfile();
        LocalDateTime oldUpdatedAt = profile.getUpdatedAt();

        profile.updateBio("New bio text");

        assertThat(profile.getBio()).isEqualTo("New bio text");
        assertThat(profile.getUpdatedAt()).isAfterOrEqualTo(oldUpdatedAt);
    }

    @Test
    void updateBio_withNull_setsToNull() {
        Profile profile = createTestProfile();

        profile.updateBio(null);

        assertThat(profile.getBio()).isNull();
    }

    @Test
    void updateBio_withEmptyString_setsToEmptyString() {
        Profile profile = createTestProfile();

        profile.updateBio("");

        assertThat(profile.getBio()).isEmpty();
    }

    @Test
    void reconstruct_recreatesProfileWithAllFields() {
        ProfileId profileId = ProfileId.of("profile-123");
        LocalDateTime createdAt = LocalDateTime.now().minusDays(30);
        LocalDateTime updatedAt = LocalDateTime.now().minusDays(1);

        Profile profile = Profile.reconstruct(
                profileId,
                "keycloak-123",
                "testuser",
                "test@example.com",
                "Display Name",
                "First",
                "Last",
                "https://avatar.com",
                "Bio text",
                createdAt,
                updatedAt
        );

        assertThat(profile.getId()).isEqualTo(profileId);
        assertThat(profile.getKeycloakId()).isEqualTo("keycloak-123");
        assertThat(profile.getUsername()).isEqualTo("testuser");
        assertThat(profile.getEmail()).isEqualTo("test@example.com");
        assertThat(profile.getDisplayName()).isEqualTo("Display Name");
        assertThat(profile.getFirstName()).isEqualTo("First");
        assertThat(profile.getLastName()).isEqualTo("Last");
        assertThat(profile.getAvatarUrl()).isEqualTo("https://avatar.com");
        assertThat(profile.getBio()).isEqualTo("Bio text");
        assertThat(profile.getCreatedAt()).isEqualTo(createdAt);
        assertThat(profile.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void profileId_of_createsProfileId() {
        ProfileId profileId = ProfileId.of("profile-123");

        assertThat(profileId.id()).isEqualTo("profile-123");
    }

    @Test
    void profileId_withNull_throwsException() {
        assertThatThrownBy(() -> ProfileId.of(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ProfileId cannot be null");
    }

    @Test
    void profileId_equality() {
        ProfileId id1 = ProfileId.of("profile-123");
        ProfileId id2 = ProfileId.of("profile-123");
        ProfileId id3 = ProfileId.of("profile-456");

        assertThat(id1).isEqualTo(id2);
        assertThat(id1).isNotEqualTo(id3);
        assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
    }

    @Test
    void profileId_toString_returnsId() {
        ProfileId profileId = ProfileId.of("profile-123");

        assertThat(profileId.toString()).isEqualTo("profile-123");
    }

    private Profile createTestProfile() {
        LocalDateTime now = LocalDateTime.now();
        return new Profile(
                ProfileId.of("profile-123"),
                "keycloak-123",
                "testuser",
                "test@example.com",
                "Test User",
                "Test",
                "User",
                "https://example.com/avatar.png",
                "Original bio",
                now,
                now
        );
    }
}
