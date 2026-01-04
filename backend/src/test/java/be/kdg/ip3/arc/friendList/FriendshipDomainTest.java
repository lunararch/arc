package be.kdg.ip3.arc.friendList;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Friendship Domain")
class FriendshipDomainTest {

    private ProfileId requesterId;
    private ProfileId addresseeId;

    @BeforeEach
    void setUp() {
        requesterId = aProfileId();
        addresseeId = aProfileId();
    }

    @Nested
    @DisplayName("When creating a friend request")
    class FriendRequestCreation {

        @Test
        @DisplayName("should create friend request with valid parameters")
        void shouldCreateFriendRequestWithValidParameters() {
            // When
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertAll("friendship creation",
                    () -> assertNotNull(friendship.getId()),
                    () -> assertEquals(requesterId, friendship.getRequesterId()),
                    () -> assertEquals(addresseeId, friendship.getAddresseeId()),
                    () -> assertEquals(FriendshipStatus.PENDING, friendship.getStatus()),
                    () -> assertNotNull(friendship.getCreatedAt()),
                    () -> assertNotNull(friendship.getUpdatedAt()),
                    () -> assertTrue(friendship.isPending()),
                    () -> assertFalse(friendship.isAccepted()),
                    () -> assertFalse(friendship.isBlocked())
            );
        }

        @Test
        @DisplayName("should reject null requester ID")
        void shouldRejectNullRequesterId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Friendship.createRequest(null, addresseeId));
        }

        @Test
        @DisplayName("should reject null addressee ID")
        void shouldRejectNullAddresseeId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Friendship.createRequest(requesterId, null));
        }

        @Test
        @DisplayName("should reject sending friend request to self")
        void shouldRejectSendingFriendRequestToSelf() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Friendship.createRequest(requesterId, requesterId));
        }
    }

    @Nested
    @DisplayName("When blocking a user")
    class BlockCreation {

        @Test
        @DisplayName("should create block with valid parameters")
        void shouldCreateBlockWithValidParameters() {
            // When
            Friendship friendship = Friendship.createBlock(
                    FriendshipId.generate(), requesterId, addresseeId);

            // Then
            assertAll("block creation",
                    () -> assertNotNull(friendship.getId()),
                    () -> assertEquals(requesterId, friendship.getRequesterId()),
                    () -> assertEquals(addresseeId, friendship.getAddresseeId()),
                    () -> assertEquals(FriendshipStatus.BLOCKED, friendship.getStatus()),
                    () -> assertTrue(friendship.isBlocked())
            );
        }

        @Test
        @DisplayName("should reject blocking yourself")
        void shouldRejectBlockingYourself() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    Friendship.createBlock(FriendshipId.generate(), requesterId, requesterId));
        }
    }

    @Nested
    @DisplayName("When accepting a friend request")
    class AcceptingRequest {

        @Test
        @DisplayName("should accept pending request by addressee")
        void shouldAcceptPendingRequestByAddressee() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // When
            friendship.accept(addresseeId);

            // Then
            assertAll("accepted friendship",
                    () -> assertEquals(FriendshipStatus.ACCEPTED, friendship.getStatus()),
                    () -> assertTrue(friendship.isAccepted()),
                    () -> assertFalse(friendship.isPending())
            );
        }

        @Test
        @DisplayName("should reject accept by requester")
        void shouldRejectAcceptByRequester() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.accept(requesterId));
        }

        @Test
        @DisplayName("should reject accept by third party")
        void shouldRejectAcceptByThirdParty() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            ProfileId thirdParty = aProfileId();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.accept(thirdParty));
        }

        @Test
        @DisplayName("should reject accept of already accepted request")
        void shouldRejectAcceptOfAlreadyAcceptedRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.accept(addresseeId));
        }
    }

    @Nested
    @DisplayName("When declining a friend request")
    class DecliningRequest {

        @Test
        @DisplayName("should decline pending request by addressee")
        void shouldDeclinePendingRequestByAddressee() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // When
            friendship.decline(addresseeId);

            // Then
            assertEquals(FriendshipStatus.DECLINED, friendship.getStatus());
        }

        @Test
        @DisplayName("should reject decline by requester")
        void shouldRejectDeclineByRequester() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.decline(requesterId));
        }

        @Test
        @DisplayName("should reject decline of non-pending request")
        void shouldRejectDeclineOfNonPendingRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.decline(addresseeId));
        }
    }

    @Nested
    @DisplayName("When canceling a friend request")
    class CancelingRequest {

        @Test
        @DisplayName("should validate cancel by requester for pending request")
        void shouldValidateCancelByRequesterForPendingRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertDoesNotThrow(() -> friendship.validateCanCancel(requesterId));
        }

        @Test
        @DisplayName("should reject cancel by addressee")
        void shouldRejectCancelByAddressee() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.validateCanCancel(addresseeId));
        }

        @Test
        @DisplayName("should reject cancel of non-pending request")
        void shouldRejectCancelOfNonPendingRequest() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.validateCanCancel(requesterId));
        }
    }

    @Nested
    @DisplayName("When removing a friend")
    class RemovingFriend {

        @Test
        @DisplayName("should validate remove by requester of accepted friendship")
        void shouldValidateRemoveByRequesterOfAcceptedFriendship() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertDoesNotThrow(() -> friendship.validateCanRemove(requesterId));
        }

        @Test
        @DisplayName("should validate remove by addressee of accepted friendship")
        void shouldValidateRemoveByAddresseeOfAcceptedFriendship() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertDoesNotThrow(() -> friendship.validateCanRemove(addresseeId));
        }

        @Test
        @DisplayName("should reject remove of pending friendship")
        void shouldRejectRemoveOfPendingFriendship() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.validateCanRemove(requesterId));
        }

        @Test
        @DisplayName("should reject remove by non-participant")
        void shouldRejectRemoveByNonParticipant() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);
            ProfileId thirdParty = aProfileId();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.validateCanRemove(thirdParty));
        }
    }

    @Nested
    @DisplayName("When blocking/unblocking users")
    class BlockingUnblocking {

        @Test
        @DisplayName("should block existing friendship")
        void shouldBlockExistingFriendship() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // When
            friendship.block();

            // Then
            assertEquals(FriendshipStatus.BLOCKED, friendship.getStatus());
            assertTrue(friendship.isBlocked());
        }

        @Test
        @DisplayName("should reject blocking already blocked user")
        void shouldRejectBlockingAlreadyBlockedUser() {
            // Given
            Friendship friendship = Friendship.createBlock(
                    FriendshipId.generate(), requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, friendship::block);
        }

        @Test
        @DisplayName("should validate unblock by blocker")
        void shouldValidateUnblockByBlocker() {
            // Given
            Friendship friendship = Friendship.createBlock(
                    FriendshipId.generate(), requesterId, addresseeId);

            // Then
            assertDoesNotThrow(() -> friendship.validateCanUnblock(requesterId));
        }

        @Test
        @DisplayName("should reject unblock by blocked user")
        void shouldRejectUnblockByBlockedUser() {
            // Given
            Friendship friendship = Friendship.createBlock(
                    FriendshipId.generate(), requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.validateCanUnblock(addresseeId));
        }

        @Test
        @DisplayName("should reject unblock of non-blocked friendship")
        void shouldRejectUnblockOfNonBlockedFriendship() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    friendship.validateCanUnblock(requesterId));
        }
    }

    @Nested
    @DisplayName("When validating new friend requests")
    class ValidatingNewRequests {

        @Test
        @DisplayName("should reject new request when blocked")
        void shouldRejectNewRequestWhenBlocked() {
            // Given
            Friendship friendship = Friendship.createBlock(
                    FriendshipId.generate(), requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, friendship::validateCanSendNewRequest);
        }

        @Test
        @DisplayName("should reject new request when already friends")
        void shouldRejectNewRequestWhenAlreadyFriends() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
            friendship.accept(addresseeId);

            // Then
            assertThrows(IllegalStateException.class, friendship::validateCanSendNewRequest);
        }

        @Test
        @DisplayName("should reject new request when pending request exists")
        void shouldRejectNewRequestWhenPendingRequestExists() {
            // Given
            Friendship friendship = Friendship.createRequest(requesterId, addresseeId);

            // Then
            assertThrows(IllegalStateException.class, friendship::validateCanSendNewRequest);
        }
    }

    @Nested
    @DisplayName("When reconstructing a friendship")
    class FriendshipReconstruction {

        @Test
        @DisplayName("should reconstruct friendship with all fields")
        void shouldReconstructFriendshipWithAllFields() {
            // Given
            Friendship original = Friendship.createRequest(requesterId, addresseeId);
            original.accept(addresseeId);

            // When
            Friendship reconstructed = Friendship.reconstruct(
                    original.getId(),
                    original.getRequesterId(),
                    original.getAddresseeId(),
                    original.getStatus(),
                    original.getCreatedAt(),
                    original.getUpdatedAt()
            );

            // Then
            assertAll("reconstructed friendship",
                    () -> assertEquals(original.getId(), reconstructed.getId()),
                    () -> assertEquals(original.getRequesterId(), reconstructed.getRequesterId()),
                    () -> assertEquals(original.getAddresseeId(), reconstructed.getAddresseeId()),
                    () -> assertEquals(original.getStatus(), reconstructed.getStatus())
            );
        }
    }
}
