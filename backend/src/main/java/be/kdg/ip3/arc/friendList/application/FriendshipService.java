package be.kdg.ip3.arc.friendList.application;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipId;
import be.kdg.ip3.arc.friendList.domain.FriendshipRepository;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.friendList.exceptions.FriendRequestAlreadyExistsException;
import be.kdg.ip3.arc.friendList.exceptions.FriendshipNotFoundException;
import be.kdg.ip3.arc.friendList.exceptions.FriendshipUnauthorizedException;
import be.kdg.ip3.arc.friendList.exceptions.InvalidFriendshipOperationException;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final ProfileService profileService;

    public FriendshipService(FriendshipRepository friendshipRepository, ProfileService profileService) {
        this.friendshipRepository = friendshipRepository;
        this.profileService = profileService;
    }

    public Friendship sendFriendRequest(String addresseeId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String requesterId = currentProfile.getId().id();

        if (requesterId.equals(addresseeId)) {
            throw new InvalidFriendshipOperationException("Cannot send friend request to yourself");
        }

        Optional<Friendship> existingFriendship = friendshipRepository.findFriendshipBetweenUsers(requesterId, addresseeId);
        if (existingFriendship.isPresent()) {
            Friendship friendship = existingFriendship.get();
            if (friendship.isBlocked()) {
                throw new InvalidFriendshipOperationException("Cannot send friend request to this user");
            }
            if (friendship.isAccepted()) {
                throw new FriendRequestAlreadyExistsException("You are already friends with this user");
            }
            if (friendship.isPending()) {
                throw new FriendRequestAlreadyExistsException("A friend request already exists between you and this user");
            }
        }

        Friendship friendship = Friendship.createRequest(FriendshipId.generate(), requesterId, addresseeId);
        return friendshipRepository.save(friendship);
    }

    public Friendship acceptFriendRequest(String friendshipId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        if (!friendship.getAddresseeId().equals(currentUserId)) {
            throw new FriendshipUnauthorizedException("You are not authorized to accept this friend request");
        }

        if (!friendship.isPending()) {
            throw new InvalidFriendshipOperationException("This friend request is no longer pending");
        }

        friendship.accept();
        return friendshipRepository.save(friendship);
    }

    public Friendship declineFriendRequest(String friendshipId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        if (!friendship.getAddresseeId().equals(currentUserId)) {
            throw new FriendshipUnauthorizedException("You are not authorized to decline this friend request");
        }

        if (!friendship.isPending()) {
            throw new InvalidFriendshipOperationException("This friend request is no longer pending");
        }

        friendship.decline();
        return friendshipRepository.save(friendship);
    }

    public void cancelFriendRequest(String friendshipId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friend request not found"));

        if (!friendship.getRequesterId().equals(currentUserId)) {
            throw new FriendshipUnauthorizedException("You are not authorized to cancel this friend request");
        }

        if (!friendship.isPending()) {
            throw new InvalidFriendshipOperationException("This friend request is no longer pending");
        }

        friendshipRepository.delete(friendship);
    }

    public void removeFriend(String friendshipId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));

        if (!friendship.involvesUser(currentUserId)) {
            throw new FriendshipUnauthorizedException("You are not authorized to remove this friendship");
        }

        if (!friendship.isAccepted()) {
            throw new InvalidFriendshipOperationException("This is not an active friendship");
        }

        friendshipRepository.delete(friendship);
    }

    public Friendship blockUser(String userIdToBlock) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        if (currentUserId.equals(userIdToBlock)) {
            throw new InvalidFriendshipOperationException("Cannot block yourself");
        }

        Optional<Friendship> existingFriendship = friendshipRepository.findFriendshipBetweenUsers(currentUserId, userIdToBlock);

        Friendship friendship;
        if (existingFriendship.isPresent()) {
            friendship = existingFriendship.get();
            if (friendship.isBlocked()) {
                throw new InvalidFriendshipOperationException("User is already blocked");
            }
            friendship.block();
        } else {
            friendship = new Friendship(
                    FriendshipId.generate(),
                    currentUserId,
                    userIdToBlock,
                    FriendshipStatus.BLOCKED,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
        }

        return friendshipRepository.save(friendship);
    }

    public void unblockUser(String friendshipId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Block record not found"));

        if (!friendship.getRequesterId().equals(currentUserId)) {
            throw new FriendshipUnauthorizedException("You are not authorized to unblock this user");
        }

        if (!friendship.isBlocked()) {
            throw new InvalidFriendshipOperationException("This user is not blocked");
        }

        friendshipRepository.delete(friendship);
    }

    public List<Friendship> getFriends() {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();
        return friendshipRepository.findAcceptedFriendshipsByUserId(currentUserId);
    }

    public List<Friendship> getPendingFriendRequests() {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();
        return friendshipRepository.findPendingRequestsForUser(currentUserId);
    }

    public List<Friendship> getSentFriendRequests() {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();
        return friendshipRepository.findSentPendingRequestsByUser(currentUserId);
    }

    public Optional<Friendship> getFriendshipWithUser(String userId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();
        return friendshipRepository.findFriendshipBetweenUsers(currentUserId, userId);
    }

    public Friendship getFriendshipById(String friendshipId) {
        return friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new FriendshipNotFoundException("Friendship not found"));
    }

    public boolean areFriends(String userId1, String userId2) {
        return friendshipRepository.findFriendshipBetweenUsers(userId1, userId2)
                .map(Friendship::isAccepted)
                .orElse(false);
    }

    public Friendship sendFriendRequestByUsername(String username) {
        Profile addresseeProfile = profileService.getProfileByUsername(username);
        return sendFriendRequest(addresseeProfile.getId().id());
    }
}
