package be.kdg.ip3.arc.friendList.domain;

import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository {
    Friendship save(Friendship friendship);

    Optional<Friendship> findById(FriendshipId friendshipId);

    Optional<Friendship> findByRequesterIdAndAddresseeId(ProfileId requesterId, ProfileId addresseeId);

    Optional<Friendship> findFriendshipBetweenUsers(ProfileId userId1, ProfileId userId2);

    List<Friendship> findAllByUserId(ProfileId userId);

    List<Friendship> findAcceptedFriendshipsByUserId(ProfileId userId);

    List<Friendship> findPendingRequestsForUser(ProfileId userId);

    List<Friendship> findSentPendingRequestsByUser(ProfileId userId);

    void delete(Friendship friendship);

    boolean existsFriendshipBetweenUsers(ProfileId userId1, ProfileId userId2);
}
