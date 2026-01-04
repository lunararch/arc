package be.kdg.ip3.arc.friendList;

import be.kdg.ip3.arc.friendList.application.FriendshipService;
import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.friendList.exceptions.FriendshipNotFoundException;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.testutil.InMemoryFriendshipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Friendship Service")
class FriendshipServiceSociableTest {

    private FriendshipService friendshipService;
    private InMemoryFriendshipRepository friendshipRepository;
    private ProfileFacade profileFacade;

    private Profile currentProfile;
    private Profile otherProfile;
    private ProfileId currentUserId;
    private ProfileId otherUserId;

    @BeforeEach
    void setUp() {
        friendshipRepository = new InMemoryFriendshipRepository();
        profileFacade = mock(ProfileFacade.class);

        friendshipService = new FriendshipService(friendshipRepository, profileFacade);

        currentProfile = aProfile()
                .withKeycloakId("kc-current")
                .withUsername("currentuser")
                .build();
        otherProfile = aProfile()
                .withKeycloakId("kc-other")
                .withUsername("otheruser")
                .build();

        currentUserId = currentProfile.getId();
        otherUserId = otherProfile.getId();

        when(profileFacade.getCurrentProfile()).thenReturn(currentProfile);
    }

    @Nested
    @DisplayName("When sending friend requests")
    class SendingFriendRequests {

        @Test
        @DisplayName("should create and persist new friend request")
        void shouldCreateAndPersistNewFriendRequest() {
            // When
            Friendship friendship = friendshipService.sendFriendRequest(otherUserId);

            // Then
            assertNotNull(friendship);
            assertEquals(currentUserId, friendship.getRequesterId());
            assertEquals(otherUserId, friendship.getAddresseeId());
            assertEquals(FriendshipStatus.PENDING, friendship.getStatus());
            assertEquals(1, friendshipRepository.count());
        }

        @Test
        @DisplayName("should reject duplicate friend request")
        void shouldRejectDuplicateFriendRequest() {
            // Given
            friendshipService.sendFriendRequest(otherUserId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.sendFriendRequest(otherUserId));
        }

        @Test
        @DisplayName("should reject friend request to already accepted friend")
        void shouldRejectFriendRequestToAlreadyAcceptedFriend() {
            // Given
            Friendship existingFriendship = Friendship.createRequest(currentUserId, otherUserId);
            existingFriendship.accept(otherUserId);
            friendshipRepository.save(existingFriendship);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.sendFriendRequest(otherUserId));
        }

        @Test
        @DisplayName("should reject friend request to blocked user")
        void shouldRejectFriendRequestToBlockedUser() {
            // Given
            Friendship blockedFriendship = aFriendship()
                    .withRequesterId(otherUserId)
                    .withAddresseeId(currentUserId)
                    .buildBlocked();
            friendshipRepository.save(blockedFriendship);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.sendFriendRequest(otherUserId));
        }

        @Test
        @DisplayName("should send friend request by username")
        void shouldSendFriendRequestByUsername() {
            // Given
            when(profileFacade.getProfileByUsername("otheruser")).thenReturn(otherProfile);

            // When
            Friendship friendship = friendshipService.sendFriendRequestByUsername("otheruser");

            // Then
            assertNotNull(friendship);
            assertEquals(currentUserId, friendship.getRequesterId());
            assertEquals(otherUserId, friendship.getAddresseeId());
        }
    }

    @Nested
    @DisplayName("When accepting friend requests")
    class AcceptingFriendRequests {

        @Test
        @DisplayName("should accept pending friend request")
        void shouldAcceptPendingFriendRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(otherUserId, currentUserId);
            friendshipRepository.save(friendship);

            // When
            Friendship acceptedFriendship = friendshipService.acceptFriendRequest(friendship.getId());

            // Then
            assertEquals(FriendshipStatus.ACCEPTED, acceptedFriendship.getStatus());
            assertTrue(acceptedFriendship.isAccepted());
        }

        @Test
        @DisplayName("should persist accepted state")
        void shouldPersistAcceptedState() {
            // Given
            Friendship friendship = Friendship.createRequest(otherUserId, currentUserId);
            friendshipRepository.save(friendship);

            // When
            friendshipService.acceptFriendRequest(friendship.getId());

            // Then
            Friendship retrieved = friendshipRepository.findById(friendship.getId()).orElseThrow();
            assertTrue(retrieved.isAccepted());
        }

        @Test
        @DisplayName("should throw when friend request not found")
        void shouldThrowWhenFriendRequestNotFound() {
            // Given
            var nonExistentId = FriendshipId.generate();

            // Then
            assertThrows(FriendshipNotFoundException.class, () ->
                    friendshipService.acceptFriendRequest(nonExistentId));
        }

        @Test
        @DisplayName("should reject accepting own friend request")
        void shouldRejectAcceptingOwnFriendRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(currentUserId, otherUserId);
            friendshipRepository.save(friendship);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.acceptFriendRequest(friendship.getId()));
        }
    }

    @Nested
    @DisplayName("When declining friend requests")
    class DecliningFriendRequests {

        @Test
        @DisplayName("should decline pending friend request")
        void shouldDeclinePendingFriendRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(otherUserId, currentUserId);
            friendshipRepository.save(friendship);

            // When
            Friendship declinedFriendship = friendshipService.declineFriendRequest(friendship.getId());

            // Then
            assertEquals(FriendshipStatus.DECLINED, declinedFriendship.getStatus());
            assertFalse(declinedFriendship.isAccepted());
            assertFalse(declinedFriendship.isPending());
        }

        @Test
        @DisplayName("should throw when declining non-existent request")
        void shouldThrowWhenDecliningNonExistentRequest() {
            // Given
            var nonExistentId = FriendshipId.generate();

            // Then
            assertThrows(FriendshipNotFoundException.class, () ->
                    friendshipService.declineFriendRequest(nonExistentId));
        }
    }

    @Nested
    @DisplayName("When cancelling friend requests")
    class CancellingFriendRequests {

        @Test
        @DisplayName("should cancel own pending friend request")
        void shouldCancelOwnPendingFriendRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(currentUserId, otherUserId);
            friendshipRepository.save(friendship);

            // When
            friendshipService.cancelFriendRequest(friendship.getId());

            // Then
            assertTrue(friendshipRepository.findById(friendship.getId()).isEmpty());
        }

        @Test
        @DisplayName("should reject cancelling someone else's request")
        void shouldRejectCancellingSomeoneElsesRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(otherUserId, currentUserId);
            friendshipRepository.save(friendship);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.cancelFriendRequest(friendship.getId()));
        }
    }

    @Nested
    @DisplayName("When removing friends")
    class RemovingFriends {

        @Test
        @DisplayName("should remove accepted friendship")
        void shouldRemoveAcceptedFriendship() {
            // Given
            Friendship friendship = aFriendship()
                    .withRequesterId(currentUserId)
                    .withAddresseeId(otherUserId)
                    .buildAccepted();
            friendshipRepository.save(friendship);

            // When
            friendshipService.removeFriend(friendship.getId());

            // Then
            assertTrue(friendshipRepository.findById(friendship.getId()).isEmpty());
        }

        @Test
        @DisplayName("should allow addressee to remove friendship too")
        void shouldAllowAddresseeToRemoveFriendshipToo() {
            // Given
            Friendship friendship = aFriendship()
                    .withRequesterId(otherUserId)
                    .withAddresseeId(currentUserId)
                    .buildAccepted();
            friendshipRepository.save(friendship);

            // When
            friendshipService.removeFriend(friendship.getId());

            // Then
            assertTrue(friendshipRepository.findById(friendship.getId()).isEmpty());
        }

        @Test
        @DisplayName("should throw when removing non-accepted friendship")
        void shouldThrowWhenRemovingNonAcceptedFriendship() {
            // Given
            Friendship friendship = Friendship.createRequest(currentUserId, otherUserId);
            friendshipRepository.save(friendship);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.removeFriend(friendship.getId()));
        }
    }

    @Nested
    @DisplayName("When blocking users")
    class BlockingUsers {

        @Test
        @DisplayName("should block user without existing friendship")
        void shouldBlockUserWithoutExistingFriendship() {
            // When
            Friendship friendship = friendshipService.blockUser(otherUserId);

            // Then
            assertNotNull(friendship);
            assertEquals(FriendshipStatus.BLOCKED, friendship.getStatus());
            assertTrue(friendship.isBlocked());
        }

        @Test
        @DisplayName("should block existing friend")
        void shouldBlockExistingFriend() {
            // Given
            Friendship existingFriendship = aFriendship()
                    .withRequesterId(currentUserId)
                    .withAddresseeId(otherUserId)
                    .buildAccepted();
            friendshipRepository.save(existingFriendship);

            // When
            Friendship blockedFriendship = friendshipService.blockUser(otherUserId);

            // Then
            assertTrue(blockedFriendship.isBlocked());
            assertEquals(1, friendshipRepository.count());
        }
    }

    @Nested
    @DisplayName("When unblocking users")
    class UnblockingUsers {

        @Test
        @DisplayName("should unblock user")
        void shouldUnblockUser() {
            // Given
            Friendship blockedFriendship = Friendship.createBlock(
                    FriendshipId.generate(),
                    currentUserId,
                    otherUserId
            );
            friendshipRepository.save(blockedFriendship);

            // When
            friendshipService.unblockUser(blockedFriendship.getId());

            // Then
            assertTrue(friendshipRepository.findById(blockedFriendship.getId()).isEmpty());
        }

        @Test
        @DisplayName("should reject unblocking by non-blocker")
        void shouldRejectUnblockingByNonBlocker() {
            // Given
            Friendship blockedFriendship = Friendship.createBlock(
                    FriendshipId.generate(),
                    otherUserId,
                    currentUserId
            );
            friendshipRepository.save(blockedFriendship);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendshipService.unblockUser(blockedFriendship.getId()));
        }
    }

    @Nested
    @DisplayName("When querying friendships")
    class QueryingFriendships {

        @Test
        @DisplayName("should return current user's friends")
        void shouldReturnCurrentUsersFriends() {
            // Given
            ProfileId friend1Id = aProfileId();
            ProfileId friend2Id = aProfileId();

            Friendship friendship1 = aFriendship()
                    .withRequesterId(currentUserId)
                    .withAddresseeId(friend1Id)
                    .buildAccepted();
            Friendship friendship2 = aFriendship()
                    .withRequesterId(friend2Id)
                    .withAddresseeId(currentUserId)
                    .buildAccepted();
            friendshipRepository.save(friendship1);
            friendshipRepository.save(friendship2);

            // When
            List<Friendship> friends = friendshipService.getCurrentUserFriends();

            // Then
            assertEquals(2, friends.size());
        }

        @Test
        @DisplayName("should return pending received requests")
        void shouldReturnPendingReceivedRequests() {
            // Given
            Friendship pendingReceived = Friendship.createRequest(otherUserId, currentUserId);
            Friendship pendingSent = Friendship.createRequest(currentUserId, aProfileId());
            friendshipRepository.save(pendingReceived);
            friendshipRepository.save(pendingSent);

            // When
            List<Friendship> receivedRequests = friendshipService.getPendingReceivedRequests();

            // Then
            assertEquals(1, receivedRequests.size());
            assertEquals(pendingReceived.getId(), receivedRequests.get(0).getId());
        }

        @Test
        @DisplayName("should return pending sent requests")
        void shouldReturnPendingSentRequests() {
            // Given
            Friendship pendingSent = Friendship.createRequest(currentUserId, otherUserId);
            Friendship pendingReceived = Friendship.createRequest(aProfileId(), currentUserId);
            friendshipRepository.save(pendingSent);
            friendshipRepository.save(pendingReceived);

            // When
            List<Friendship> sentRequests = friendshipService.getPendingSentRequests();

            // Then
            assertEquals(1, sentRequests.size());
            assertEquals(pendingSent.getId(), sentRequests.get(0).getId());
        }

        @Test
        @DisplayName("should check if two users are friends")
        void shouldCheckIfTwoUsersAreFriends() {
            // Given
            Friendship friendship = aFriendship()
                    .withRequesterId(currentUserId)
                    .withAddresseeId(otherUserId)
                    .buildAccepted();
            friendshipRepository.save(friendship);

            // When/Then
            assertTrue(friendshipService.areFriends(currentUserId, otherUserId));
            assertTrue(friendshipService.areFriends(otherUserId, currentUserId));
        }

        @Test
        @DisplayName("should return false when users are not friends")
        void shouldReturnFalseWhenUsersAreNotFriends() {
            // When/Then
            assertFalse(friendshipService.areFriends(currentUserId, otherUserId));
        }

        @Test
        @DisplayName("should return false for pending friendship")
        void shouldReturnFalseForPendingFriendship() {
            // Given
            Friendship pending = Friendship.createRequest(currentUserId, otherUserId);
            friendshipRepository.save(pending);

            // When/Then
            assertFalse(friendshipService.areFriends(currentUserId, otherUserId));
        }

        @Test
        @DisplayName("should get friendship with specific user")
        void shouldGetFriendshipWithSpecificUser() {
            // Given
            Friendship friendship = Friendship.createRequest(currentUserId, otherUserId);
            friendshipRepository.save(friendship);

            // When
            Friendship found = friendshipService.getFriendshipWithUser(otherUserId);

            // Then
            assertEquals(friendship.getId(), found.getId());
        }

        @Test
        @DisplayName("should throw when no friendship exists with user")
        void shouldThrowWhenNoFriendshipExistsWithUser() {
            // Then
            assertThrows(FriendshipNotFoundException.class, () ->
                    friendshipService.getFriendshipWithUser(otherUserId));
        }
    }
}
