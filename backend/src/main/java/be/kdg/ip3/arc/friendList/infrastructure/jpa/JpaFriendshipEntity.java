package be.kdg.ip3.arc.friendList.infrastructure.jpa;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipId;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "friendships", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"requester_id", "addressee_id"})
})
public class JpaFriendshipEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "requester_id", nullable = false)
    private String requesterId;

    @Column(name = "addressee_id", nullable = false)
    private String addresseeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected JpaFriendshipEntity() {
    }

    public JpaFriendshipEntity(String id, String requesterId, String addresseeId,
                               FriendshipStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.requesterId = requesterId;
        this.addresseeId = addresseeId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static JpaFriendshipEntity fromDomain(Friendship friendship) {
        return new JpaFriendshipEntity(
                friendship.getId().id(),
                friendship.getRequesterId(),
                friendship.getAddresseeId(),
                friendship.getStatus(),
                friendship.getCreatedAt(),
                friendship.getUpdatedAt()
        );
    }

    public Friendship toDomain() {
        return Friendship.reconstruct(
                new FriendshipId(this.id),
                this.requesterId,
                this.addresseeId,
                this.status,
                this.createdAt,
                this.updatedAt
        );
    }
}
