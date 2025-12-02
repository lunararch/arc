package be.kdg.ip3.arc.friendList.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository {
    Friendship save(Friendship friendship);

    Optional<Friendship> findById(String friendshipId);

    Optional<Friendship> findByRequesterIdAndAddresseeId(String requesterId, String addresseeId);

    Optional<Friendship> findFriendshipBetweenUsers(String userId1, String userId2);

    List<Friendship> findAllByUserId(String userId);

    List<Friendship> findAcceptedFriendshipsByUserId(String userId);

    List<Friendship> findPendingRequestsForUser(String userId);

    List<Friendship> findSentPendingRequestsByUser(String userId);

    void delete(Friendship friendship);

    boolean existsFriendshipBetweenUsers(String userId1, String userId2);
}
