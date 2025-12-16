package be.kdg.ip3.arc.friendList.application;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipRepository;
import be.kdg.ip3.arc.friendList.exceptions.FriendshipNotFoundException;
import be.kdg.ip3.arc.friendList.shared.FriendshipFacade;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FriendshipService implements FriendshipFacade {

    private final FriendshipRepository friendshipRepository;
    private final ProfileFacade profileFacade;

    public FriendshipService(FriendshipRepository friendshipRepository, ProfileFacade profileFacade) {
        this.friendshipRepository = friendshipRepository;
        this.profileFacade = profileFacade;
    }

    @Override
    public Friendship sendFriendRequest(ProfileId addresseeId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId requesterId = currentProfile.getId();

        Optional<Friendship> existingFriendship = friendshipRepository.findFriendshipBetweenUsers(requesterId, addresseeId);
        existingFriendship.ifPresent(Friendship::validateCanSendNewRequest);

        Friendship friendship = Friendship.createRequest(requesterId, addresseeId);
        return friendshipRepository.save(friendship);
    }

    @Override
    public Friendship acceptFriendRequest(FriendshipId friendshipId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        friendship.accept(currentUserId);
        return friendshipRepository.save(friendship);
    }

    @Override
    public Friendship declineFriendRequest(FriendshipId friendshipId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        friendship.decline(currentUserId);
        return friendshipRepository.save(friendship);
    }

    public void cancelFriendRequest(FriendshipId friendshipId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        friendship.validateCanCancel(currentUserId);
        friendshipRepository.delete(friendship);
    }

    @Override
    public void removeFriend(FriendshipId friendshipId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));

        friendship.validateCanRemove(currentUserId);
        friendshipRepository.delete(friendship);
    }

    public Friendship blockUser(ProfileId userIdToBlock) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        Optional<Friendship> existingFriendship = friendshipRepository.findFriendshipBetweenUsers(currentUserId, userIdToBlock);

        Friendship friendship;
        if (existingFriendship.isPresent()) {
            friendship = existingFriendship.get();
            friendship.block();
        } else {
            friendship = Friendship.createBlock(FriendshipId.generate(), currentUserId, userIdToBlock);
        }

        return friendshipRepository.save(friendship);
    }

    public void unblockUser(FriendshipId friendshipId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Block record not found"));

        friendship.validateCanUnblock(currentUserId);
        friendshipRepository.delete(friendship);
    }

    @Override
    public List<Friendship> getCurrentUserFriends() {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();
        return friendshipRepository.findAcceptedFriendshipsByUserId(currentUserId);
    }

    @Override
    public List<Friendship> getPendingReceivedRequests() {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();
        return friendshipRepository.findPendingRequestsForUser(currentUserId);
    }

    @Override
    public List<Friendship> getPendingSentRequests() {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();
        return friendshipRepository.findSentPendingRequestsByUser(currentUserId);
    }

    public Friendship getFriendshipWithUser(ProfileId userId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();
        return friendshipRepository.findFriendshipBetweenUsers(currentUserId, userId).orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
    }

    public Friendship getFriendshipById(FriendshipId friendshipId) {
        return friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
    }

    @Override
    public boolean areFriends(ProfileId userId1, ProfileId userId2) {
        return friendshipRepository.findFriendshipBetweenUsers(userId1, userId2)
                .map(Friendship::isAccepted)
                .orElse(false);
    }

    public Friendship sendFriendRequestByUsername(String username) {
        Profile addresseeProfile = profileFacade.getProfileByUsername(username);
        return sendFriendRequest(addresseeProfile.getId());
    }
}
