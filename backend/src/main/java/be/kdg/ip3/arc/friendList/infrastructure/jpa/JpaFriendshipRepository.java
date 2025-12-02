package be.kdg.ip3.arc.friendList.infrastructure.jpa;

import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, String> {

    Optional<JpaFriendshipEntity> findByRequesterIdAndAddresseeId(String requesterId, String addresseeId);

    @Query("SELECT f FROM JpaFriendshipEntity f WHERE " +
            "(f.requesterId = :userId1 AND f.addresseeId = :userId2) OR " +
            "(f.requesterId = :userId2 AND f.addresseeId = :userId1)")
    Optional<JpaFriendshipEntity> findFriendshipBetweenUsers(@Param("userId1") String userId1,
                                                             @Param("userId2") String userId2);

    @Query("SELECT f FROM JpaFriendshipEntity f WHERE f.requesterId = :userId OR f.addresseeId = :userId")
    List<JpaFriendshipEntity> findAllByUserId(@Param("userId") String userId);

    @Query("SELECT f FROM JpaFriendshipEntity f WHERE " +
            "(f.requesterId = :userId OR f.addresseeId = :userId) AND f.status = :status")
    List<JpaFriendshipEntity> findByUserIdAndStatus(@Param("userId") String userId,
                                                    @Param("status") FriendshipStatus status);

    @Query("SELECT f FROM JpaFriendshipEntity f WHERE f.addresseeId = :userId AND f.status = 'PENDING'")
    List<JpaFriendshipEntity> findPendingRequestsForUser(@Param("userId") String userId);

    @Query("SELECT f FROM JpaFriendshipEntity f WHERE f.requesterId = :userId AND f.status = 'PENDING'")
    List<JpaFriendshipEntity> findSentPendingRequestsByUser(@Param("userId") String userId);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM JpaFriendshipEntity f WHERE " +
            "(f.requesterId = :userId1 AND f.addresseeId = :userId2) OR " +
            "(f.requesterId = :userId2 AND f.addresseeId = :userId1)")
    boolean existsFriendshipBetweenUsers(@Param("userId1") String userId1, @Param("userId2") String userId2);
}
