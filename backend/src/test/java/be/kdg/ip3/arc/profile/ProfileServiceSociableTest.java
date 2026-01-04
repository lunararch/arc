package be.kdg.ip3.arc.profile;

import be.kdg.ip3.arc.auth.application.AuthenticationFacade;
import be.kdg.ip3.arc.friendList.shared.FriendshipFacade;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.exceptions.ProfileNotFoundException;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.testutil.InMemoryProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Profile Service")
class ProfileServiceSociableTest {

    private ProfileService profileService;
    private InMemoryProfileRepository profileRepository;
    private AuthenticationFacade authenticationFacade;
    private FriendshipFacade friendshipFacade;

    private Profile existingProfile;
    private static final String CURRENT_USERNAME = "currentuser";
    private static final String KEYCLOAK_ID = "kc-12345";

    @BeforeEach
    void setUp() {
        profileRepository = new InMemoryProfileRepository();
        authenticationFacade = mock(AuthenticationFacade.class);
        friendshipFacade = mock(FriendshipFacade.class);

        profileService = new ProfileService(profileRepository, authenticationFacade, friendshipFacade);

        existingProfile = aProfile()
                .withKeycloakId(KEYCLOAK_ID)
                .withUsername(CURRENT_USERNAME)
                .withEmail("current@example.com")
                .withDisplayName("Current User")
                .build();
        profileRepository.save(existingProfile);

        when(authenticationFacade.getCurrentUsername()).thenReturn(CURRENT_USERNAME);
        when(authenticationFacade.getCurrentUserId()).thenReturn(KEYCLOAK_ID);
    }

    @Nested
    @DisplayName("When getting profile by ID")
    class GettingProfileById {

        @Test
        @DisplayName("should return profile when found by profile ID")
        void shouldReturnProfileWhenFoundByProfileId() {
            // When
            Profile found = profileService.getProfileById(existingProfile.getId());

            // Then
            assertNotNull(found);
            assertEquals(existingProfile.getUsername(), found.getUsername());
        }

        @Test
        @DisplayName("should return profile when found by keycloak ID")
        void shouldReturnProfileWhenFoundByKeycloakId() {
            // When
            Profile found = profileService.getProfileById(ProfileId.of(KEYCLOAK_ID));

            // Then
            assertNotNull(found);
            assertEquals(existingProfile.getUsername(), found.getUsername());
        }

        @Test
        @DisplayName("should throw when profile not found")
        void shouldThrowWhenProfileNotFound() {
            // Given
            ProfileId unknownId = aProfileId();

            // Then
            assertThrows(ProfileNotFoundException.class, () ->
                    profileService.getProfileById(unknownId));
        }
    }

    @Nested
    @DisplayName("When getting profile by username")
    class GettingProfileByUsername {

        @Test
        @DisplayName("should return profile when found")
        void shouldReturnProfileWhenFound() {
            // When
            Profile found = profileService.getProfileByUsername(CURRENT_USERNAME);

            // Then
            assertNotNull(found);
            assertEquals(CURRENT_USERNAME, found.getUsername());
        }

        @Test
        @DisplayName("should throw when profile not found")
        void shouldThrowWhenProfileNotFound() {
            // Then
            assertThrows(ProfileNotFoundException.class, () ->
                    profileService.getProfileByUsername("nonexistent"));
        }
    }

    @Nested
    @DisplayName("When searching users")
    class SearchingUsers {

        @Test
        @DisplayName("should return matching users excluding current user")
        void shouldReturnMatchingUsersExcludingCurrentUser() {
            // Given
            Profile otherUser1 = aProfile()
                    .withUsername("player1")
                    .withDisplayName("Player One")
                    .build();
            Profile otherUser2 = aProfile()
                    .withUsername("player2")
                    .withDisplayName("Player Two")
                    .build();
            profileRepository.save(otherUser1);
            profileRepository.save(otherUser2);

            // When
            List<Profile> results = profileService.searchUsers("player", 10);

            // Then
            assertEquals(2, results.size());
            assertFalse(results.stream().anyMatch(p -> p.getUsername().equals(CURRENT_USERNAME)));
        }

        @Test
        @DisplayName("should respect limit")
        void shouldRespectLimit() {
            // Given
            for (int i = 0; i < 5; i++) {
                profileRepository.save(aProfile()
                        .withUsername("player" + i)
                        .build());
            }

            // When
            List<Profile> results = profileService.searchUsers("player", 2);

            // Then
            assertEquals(2, results.size());
        }

        @Test
        @DisplayName("should return empty list when no matches")
        void shouldReturnEmptyListWhenNoMatches() {
            // When
            List<Profile> results = profileService.searchUsers("xyz", 10);

            // Then
            assertTrue(results.isEmpty());
        }
    }

    @Nested
    @DisplayName("When getting current profile")
    class GettingCurrentProfile {

        @Test
        @DisplayName("should return existing profile")
        void shouldReturnExistingProfile() {
            // When
            Profile profile = profileService.getCurrentProfile();

            // Then
            assertNotNull(profile);
            assertEquals(CURRENT_USERNAME, profile.getUsername());
        }

        @Test
        @DisplayName("should create new profile if not exists")
        void shouldCreateNewProfileIfNotExists() {
            // Given
            profileRepository.clear();
            when(authenticationFacade.getClaimAsString("email")).thenReturn("new@example.com");
            when(authenticationFacade.getClaimAsString("given_name")).thenReturn("New");
            when(authenticationFacade.getClaimAsString("family_name")).thenReturn("User");

            // When
            Profile profile = profileService.getCurrentProfile();

            // Then
            assertNotNull(profile);
            assertEquals(CURRENT_USERNAME, profile.getUsername());
            assertEquals("new@example.com", profile.getEmail());
            assertEquals("New", profile.getDisplayName());
            assertEquals(1, profileRepository.count());
        }
    }

    @Nested
    @DisplayName("When updating profile")
    class UpdatingProfile {

        @Test
        @DisplayName("should update display name")
        void shouldUpdateDisplayName() {
            // When
            Profile updated = profileService.updateCurrentProfile("New Display Name", null, null);

            // Then
            assertEquals("New Display Name", updated.getDisplayName());
        }

        @Test
        @DisplayName("should update avatar URL")
        void shouldUpdateAvatarUrl() {
            // When
            Profile updated = profileService.updateCurrentProfile(null, "https://example.com/avatar.png", null);

            // Then
            assertEquals("https://example.com/avatar.png", updated.getAvatarUrl());
        }

        @Test
        @DisplayName("should update bio")
        void shouldUpdateBio() {
            // When
            Profile updated = profileService.updateCurrentProfile(null, null, "My new bio");

            // Then
            assertEquals("My new bio", updated.getBio());
        }

        @Test
        @DisplayName("should update multiple fields")
        void shouldUpdateMultipleFields() {
            // When
            Profile updated = profileService.updateCurrentProfile(
                    "Updated Name",
                    "https://example.com/new-avatar.png",
                    "Updated bio"
            );

            // Then
            assertAll("updated profile",
                    () -> assertEquals("Updated Name", updated.getDisplayName()),
                    () -> assertEquals("https://example.com/new-avatar.png", updated.getAvatarUrl()),
                    () -> assertEquals("Updated bio", updated.getBio())
            );
        }

        @Test
        @DisplayName("should persist updates")
        void shouldPersistUpdates() {
            // When
            profileService.updateCurrentProfile("Persisted Name", null, null);

            // Then
            Profile retrieved = profileService.getCurrentProfile();
            assertEquals("Persisted Name", retrieved.getDisplayName());
        }
    }

    @Nested
    @DisplayName("When updating privacy settings")
    class UpdatingPrivacySettings {

        @Test
        @DisplayName("should update all privacy settings")
        void shouldUpdateAllPrivacySettings() {
            // When
            Profile updated = profileService.updatePrivacySettings(false, false, false);

            // Then
            assertAll("privacy settings",
                    () -> assertFalse(updated.isBioPublic()),
                    () -> assertFalse(updated.isStatisticsPublic()),
                    () -> assertFalse(updated.isAchievementsPublic())
            );
        }

        @Test
        @DisplayName("should persist privacy settings")
        void shouldPersistPrivacySettings() {
            // When
            profileService.updatePrivacySettings(false, true, false);

            // Then
            Profile retrieved = profileService.getCurrentProfile();
            assertFalse(retrieved.isBioPublic());
            assertTrue(retrieved.isStatisticsPublic());
            assertFalse(retrieved.isAchievementsPublic());
        }
    }

    @Nested
    @DisplayName("When checking friendship status")
    class CheckingFriendshipStatus {

        @Test
        @DisplayName("should return true when users are friends")
        void shouldReturnTrueWhenUsersAreFriends() {
            // Given
            ProfileId otherUserId = aProfileId();
            when(friendshipFacade.areFriends(existingProfile.getId(), otherUserId)).thenReturn(true);

            // When
            boolean isFriend = profileService.isCurrentUserFriendsWith(otherUserId);

            // Then
            assertTrue(isFriend);
        }

        @Test
        @DisplayName("should return false when users are not friends")
        void shouldReturnFalseWhenUsersAreNotFriends() {
            // Given
            ProfileId otherUserId = aProfileId();
            when(friendshipFacade.areFriends(any(), any())).thenReturn(false);

            // When
            boolean isFriend = profileService.isCurrentUserFriendsWith(otherUserId);

            // Then
            assertFalse(isFriend);
        }

        @Test
        @DisplayName("should return false on exception")
        void shouldReturnFalseOnException() {
            // Given
            ProfileId otherUserId = aProfileId();
            when(friendshipFacade.areFriends(any(), any())).thenThrow(new RuntimeException("Error"));

            // When
            boolean isFriend = profileService.isCurrentUserFriendsWith(otherUserId);

            // Then
            assertFalse(isFriend);
        }
    }

    @Nested
    @DisplayName("When checking if current user profile")
    class CheckingCurrentUserProfile {

        @Test
        @DisplayName("should return true for current user's profile")
        void shouldReturnTrueForCurrentUsersProfile() {
            // When
            boolean isCurrent = profileService.isCurrentUserProfile(existingProfile.getId());

            // Then
            assertTrue(isCurrent);
        }

        @Test
        @DisplayName("should return false for other user's profile")
        void shouldReturnFalseForOtherUsersProfile() {
            // Given
            ProfileId otherUserId = aProfileId();

            // When
            boolean isCurrent = profileService.isCurrentUserProfile(otherUserId);

            // Then
            assertFalse(isCurrent);
        }
    }
}
