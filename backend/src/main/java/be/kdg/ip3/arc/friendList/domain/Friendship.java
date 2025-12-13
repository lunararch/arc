package be.kdg.ip3.arc.friendList.domain;

import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;


@Getter
@AggregateRoot
public class Friendship {
    private FriendshipId id;
    private ProfileId requesterId;
    private ProfileId addresseeId;
    private FriendshipStatus status;
    private ArcDateTime createdAt;
    private ArcDateTime updatedAt;

    protected Friendship() {
    } // for JPA

    private Friendship(FriendshipId id, ProfileId requesterId, ProfileId addresseeId,
                       FriendshipStatus status, ArcDateTime createdAt, ArcDateTime updatedAt) {
        this.id = id;
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Friendship createRequest(ProfileId requesterId, ProfileId addresseeId) {
        if (requesterId == null) {
            throw new IllegalArgumentException("Requester ID cannot be null or empty");
        }
        if (addresseeId == null) {
            throw new IllegalArgumentException("Addressee ID cannot be null or empty");
        }
        if (requesterId.equals(addresseeId)) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }
        return new Friendship(
                FriendshipId.generate(),
                requesterId,
                addresseeId,
                FriendshipStatus.PENDING,
                ArcDateTime.now(),
                ArcDateTime.now()
        );
    }

    public static Friendship createBlock(FriendshipId id, ProfileId blockerId, ProfileId blockedUserId) {
        if (blockerId == null) {
            throw new IllegalArgumentException("Blocker ID cannot be null or empty");
        }
        if (blockedUserId == null) {
            throw new IllegalArgumentException("Blocked user ID cannot be null or empty");
        }
        if (blockerId.equals(blockedUserId)) {
            throw new IllegalArgumentException("Cannot block yourself");
        }
        return new Friendship(
                id,
                blockerId,
                blockedUserId,
                FriendshipStatus.BLOCKED,
                ArcDateTime.now(),
                ArcDateTime.now()
        );
    }

    public static Friendship reconstruct(FriendshipId id, ProfileId requesterId, ProfileId addresseeId,
                                         FriendshipStatus status, ArcDateTime createdAt, ArcDateTime updatedAt) {
        return new Friendship(id, requesterId, addresseeId, status, createdAt, updatedAt);
    }

    public void accept(ProfileId acceptingUserId) {
        validateIsAddressee(acceptingUserId, "accept");
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only accept pending friend requests");
        }
        this.status = FriendshipStatus.ACCEPTED;
        this.updatedAt = ArcDateTime.now();
    }

    public void decline(ProfileId decliningUserId) {
        validateIsAddressee(decliningUserId, "decline");
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only decline pending friend requests");
        }
        this.status = FriendshipStatus.DECLINED;
        this.updatedAt = ArcDateTime.now();
    }

    public void validateCanCancel(ProfileId userId) {
        if (!this.requesterId.equals(userId)) {
            throw new IllegalStateException("Only the requester can cancel this friend request");
        }
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only cancel pending friend requests");
        }
    }

    public void validateCanRemove(ProfileId userId) {
        if (!involvesUser(userId)) {
            throw new IllegalStateException("You are not part of this friendship");
        }
        if (this.status != FriendshipStatus.ACCEPTED) {
            throw new IllegalStateException("Can only remove accepted friendships");
        }
    }

    public void block() {
        if (this.status == FriendshipStatus.BLOCKED) {
            throw new IllegalStateException("User is already blocked");
        }
        this.status = FriendshipStatus.BLOCKED;
        this.updatedAt = ArcDateTime.now();
    }

    public void validateCanUnblock(ProfileId userId) {
        if (!this.requesterId.equals(userId)) {
            throw new IllegalStateException("Only the blocker can unblock this user");
        }
        if (this.status != FriendshipStatus.BLOCKED) {
            throw new IllegalStateException("This user is not blocked");
        }
    }

    public void validateCanSendNewRequest() {
        if (isBlocked()) {
            throw new IllegalStateException("Cannot send friend request to this user");
        }
        if (isAccepted()) {
            throw new IllegalStateException("You are already friends with this user");
        }
        if (isPending()) {
            throw new IllegalStateException("A friend request already exists between you and this user");
        }
    }

    public boolean isPending() {
        return this.status == FriendshipStatus.PENDING;
    }

    public boolean isAccepted() {
        return this.status == FriendshipStatus.ACCEPTED;
    }

    public boolean isBlocked() {
        return this.status == FriendshipStatus.BLOCKED;
    }

    public boolean involvesUser(ProfileId userId) {
        return this.requesterId.equals(userId) || this.addresseeId.equals(userId);
    }

    public ProfileId getOtherProfileId(ProfileId userId) {
        if (this.requesterId.equals(userId)) {
            return this.addresseeId;
        } else if (this.addresseeId.equals(userId)) {
            return this.requesterId;
        }
        throw new IllegalArgumentException("User is not part of this friendship");
    }

    private void validateIsAddressee(ProfileId userId, String action) {
        if (!this.addresseeId.equals(userId)) {
            throw new IllegalStateException("Only the addressee can " + action + " this friend request");
        }
    }
}
