package be.kdg.ip3.arc.friendList.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

@Getter
@AggregateRoot
public class Friendship {
    private FriendshipId id;
    private String requesterId;
    private String addresseeId;
    private FriendshipStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Friendship() {
    } // for JPA

    public Friendship(FriendshipId id, String requesterId, String addresseeId,
                      FriendshipStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Friendship createRequest(FriendshipId id, String requesterId, String addresseeId) {
        if (requesterId.equals(addresseeId)) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }
        return new Friendship(
                id,
                requesterId,
                addresseeId,
                FriendshipStatus.PENDING,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    public static Friendship reconstruct(FriendshipId id, String requesterId, String addresseeId,
                                         FriendshipStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Friendship(id, requesterId, addresseeId, status, createdAt, updatedAt);
    }

    public void accept() {
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only accept pending friend requests");
        }
        this.status = FriendshipStatus.ACCEPTED;
        this.updatedAt = LocalDateTime.now();
    }

    public void decline() {
        if (this.status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only decline pending friend requests");
        }
        this.status = FriendshipStatus.DECLINED;
        this.updatedAt = LocalDateTime.now();
    }

    public void block() {
        this.status = FriendshipStatus.BLOCKED;
        this.updatedAt = LocalDateTime.now();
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

    public boolean involvesUser(String userId) {
        return this.requesterId.equals(userId) || this.addresseeId.equals(userId);
    }

    public String getOtherUserId(String userId) {
        if (this.requesterId.equals(userId)) {
            return this.addresseeId;
        } else if (this.addresseeId.equals(userId)) {
            return this.requesterId;
        }
        throw new IllegalArgumentException("User is not part of this friendship");
    }
}
