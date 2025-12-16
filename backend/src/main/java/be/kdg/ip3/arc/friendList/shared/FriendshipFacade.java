package be.kdg.ip3.arc.friendList.shared;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.List;

public interface FriendshipFacade {

    Friendship sendFriendRequest(ProfileId addresseeId);

    Friendship acceptFriendRequest(FriendshipId friendshipId);

    Friendship declineFriendRequest(FriendshipId friendshipId);

    void removeFriend(FriendshipId friendshipId);

    List<Friendship> getCurrentUserFriends();

    List<Friendship> getPendingReceivedRequests();

    List<Friendship> getPendingSentRequests();

    boolean areFriends(ProfileId userId1, ProfileId userId2);
}
