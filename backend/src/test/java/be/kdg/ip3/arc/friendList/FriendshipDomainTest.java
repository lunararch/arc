package be.kdg.ip3.arc.friendList;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipId;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FriendshipDomainTest {

    @Test
    void createRequest_withValidParameters_createsPendingFriendship() {
        FriendshipId id = FriendshipId.generate();

        Friendship friendship = Friendship.createRequest(id, "requester-123", "addressee-456");

        assertThat(friendship.getId()).isEqualTo(id);
        assertThat(friendship.getRequesterId()).isEqualTo("requester-123");
        assertThat(friendship.getAddresseeId()).isEqualTo("addressee-456");
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.PENDING);
        assertThat(friendship.isPending()).isTrue();
        assertThat(friendship.getCreatedAt()).isNotNull();
        assertThat(friendship.getUpdatedAt()).isNotNull();
    }

    @Test
    void createRequest_toSelf_throwsException() {
        FriendshipId id = FriendshipId.generate();

        assertThatThrownBy(() -> Friendship.createRequest(id, "user-123", "user-123"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot send friend request to yourself");
    }

    @Test
    void accept_pendingFriendship_changesStatusToAccepted() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );
        LocalDateTime oldUpdatedAt = friendship.getUpdatedAt();

        friendship.accept();

        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(friendship.isAccepted()).isTrue();
        assertThat(friendship.isPending()).isFalse();
        assertThat(friendship.getUpdatedAt()).isAfterOrEqualTo(oldUpdatedAt);
    }

    @Test
    void accept_nonPendingFriendship_throwsException() {
        Friendship friendship = createAcceptedFriendship();

        assertThatThrownBy(() -> friendship.accept())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Can only accept pending friend requests");
    }

    @Test
    void decline_pendingFriendship_changesStatusToDeclined() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );
        LocalDateTime oldUpdatedAt = friendship.getUpdatedAt();

        friendship.decline();

        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.DECLINED);
        assertThat(friendship.isPending()).isFalse();
        assertThat(friendship.isAccepted()).isFalse();
        assertThat(friendship.getUpdatedAt()).isAfterOrEqualTo(oldUpdatedAt);
    }

    @Test
    void decline_nonPendingFriendship_throwsException() {
        Friendship friendship = createAcceptedFriendship();

        assertThatThrownBy(() -> friendship.decline())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Can only decline pending friend requests");
    }

    @Test
    void block_anyFriendship_changesStatusToBlocked() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );
        LocalDateTime oldUpdatedAt = friendship.getUpdatedAt();

        friendship.block();

        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
        assertThat(friendship.isBlocked()).isTrue();
        assertThat(friendship.getUpdatedAt()).isAfterOrEqualTo(oldUpdatedAt);
    }

    @Test
    void block_acceptedFriendship_changesStatusToBlocked() {
        Friendship friendship = createAcceptedFriendship();

        friendship.block();

        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
        assertThat(friendship.isBlocked()).isTrue();
    }

    @Test
    void isPending_returnsTrueForPendingStatus() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThat(friendship.isPending()).isTrue();
        assertThat(friendship.isAccepted()).isFalse();
        assertThat(friendship.isBlocked()).isFalse();
    }

    @Test
    void isAccepted_returnsTrueForAcceptedStatus() {
        Friendship friendship = createAcceptedFriendship();

        assertThat(friendship.isAccepted()).isTrue();
        assertThat(friendship.isPending()).isFalse();
        assertThat(friendship.isBlocked()).isFalse();
    }

    @Test
    void isBlocked_returnsTrueForBlockedStatus() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );
        friendship.block();

        assertThat(friendship.isBlocked()).isTrue();
        assertThat(friendship.isPending()).isFalse();
        assertThat(friendship.isAccepted()).isFalse();
    }

    @Test
    void involvesUser_returnsTrueForRequester() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThat(friendship.involvesUser("requester-123")).isTrue();
    }

    @Test
    void involvesUser_returnsTrueForAddressee() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThat(friendship.involvesUser("addressee-456")).isTrue();
    }

    @Test
    void involvesUser_returnsFalseForUnrelatedUser() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThat(friendship.involvesUser("other-user")).isFalse();
    }

    @Test
    void getOtherUserId_forRequester_returnsAddressee() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThat(friendship.getOtherUserId("requester-123")).isEqualTo("addressee-456");
    }

    @Test
    void getOtherUserId_forAddressee_returnsRequester() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThat(friendship.getOtherUserId("addressee-456")).isEqualTo("requester-123");
    }

    @Test
    void getOtherUserId_forUnrelatedUser_throwsException() {
        Friendship friendship = Friendship.createRequest(
                FriendshipId.generate(), "requester-123", "addressee-456"
        );

        assertThatThrownBy(() -> friendship.getOtherUserId("other-user"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User is not part of this friendship");
    }

    @Test
    void reconstruct_recreatesFriendshipWithAllFields() {
        FriendshipId id = FriendshipId.of("friendship-123");
        LocalDateTime createdAt = LocalDateTime.now().minusDays(5);
        LocalDateTime updatedAt = LocalDateTime.now().minusDays(1);

        Friendship friendship = Friendship.reconstruct(
                id,
                "requester-123",
                "addressee-456",
                FriendshipStatus.ACCEPTED,
                createdAt,
                updatedAt
        );

        assertThat(friendship.getId()).isEqualTo(id);
        assertThat(friendship.getRequesterId()).isEqualTo("requester-123");
        assertThat(friendship.getAddresseeId()).isEqualTo("addressee-456");
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(friendship.getCreatedAt()).isEqualTo(createdAt);
        assertThat(friendship.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void friendshipId_generate_createsUniqueId() {
        FriendshipId id1 = FriendshipId.generate();
        FriendshipId id2 = FriendshipId.generate();

        assertThat(id1).isNotEqualTo(id2);
        assertThat(id1.id()).startsWith("friendship-");
        assertThat(id2.id()).startsWith("friendship-");
    }

    @Test
    void friendshipId_of_createsIdFromString() {
        FriendshipId id = FriendshipId.of("friendship-123");

        assertThat(id.id()).isEqualTo("friendship-123");
    }

    @Test
    void friendshipId_withNull_throwsException() {
        assertThatThrownBy(() -> FriendshipId.of(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("FriendshipId cannot be null");
    }

    @Test
    void friendshipId_equality() {
        FriendshipId id1 = FriendshipId.of("friendship-123");
        FriendshipId id2 = FriendshipId.of("friendship-123");
        FriendshipId id3 = FriendshipId.of("friendship-456");

        assertThat(id1).isEqualTo(id2);
        assertThat(id1).isNotEqualTo(id3);
        assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
    }

    @Test
    void friendshipId_toString_returnsId() {
        FriendshipId id = FriendshipId.of("friendship-123");

        assertThat(id.toString()).isEqualTo("friendship-123");
    }

    private Friendship createAcceptedFriendship() {
        LocalDateTime now = LocalDateTime.now();
        return Friendship.reconstruct(
                FriendshipId.generate(),
                "requester-123",
                "addressee-456",
                FriendshipStatus.ACCEPTED,
                now.minusDays(1),
                now
        );
    }
}
