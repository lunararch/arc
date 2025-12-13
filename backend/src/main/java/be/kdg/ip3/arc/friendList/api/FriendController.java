package be.kdg.ip3.arc.friendList.api;

import be.kdg.ip3.arc.friendList.api.dto.*;
import be.kdg.ip3.arc.friendList.application.FriendshipService;
import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendshipService friendshipService;
    private final ProfileFacade profileFacade;

    public FriendController(FriendshipService friendshipService, ProfileFacade profileFacade) {
        this.friendshipService = friendshipService;
        this.profileFacade = profileFacade;
    }

    @GetMapping
    public ResponseEntity<List<FriendWithProfileDto>> getFriends() {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        List<Friendship> friendships = friendshipService.getCurrentUserFriends();
        List<FriendWithProfileDto> friends = friendships.stream()
                .map(friendship -> {
                    ProfileId friendId = friendship.getOtherProfileId(currentUserId);
                    Profile friendProfile = profileFacade.getProfileById(friendId);
                    return FriendWithProfileDto.from(friendship, friendProfile);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(friends);
    }

    @PostMapping("/request")
    public ResponseEntity<FriendshipDto> sendFriendRequest(@RequestBody SendFriendRequestDto request) {

        ProfileId addresseeId = ProfileId.of(request.addresseeId());
        Friendship friendship = friendshipService.sendFriendRequest(addresseeId);
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.from(friendship));
    }

    @PostMapping("/request/username")
    public ResponseEntity<FriendshipDto> sendFriendRequestByUsername(@RequestBody SendFriendRequestByUsernameDto request) {
        Friendship friendship = friendshipService.sendFriendRequestByUsername(request.username());
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.from(friendship));
    }

    @GetMapping("/requests/received")
    public ResponseEntity<List<FriendRequestDto>> getPendingFriendRequests() {
        List<Friendship> requests = friendshipService.getPendingReceivedRequests();
        List<FriendRequestDto> requestDtos = requests.stream()
                .map(friendship -> {
                    Profile requesterProfile = profileFacade.getProfileById(friendship.getRequesterId());
                    return FriendRequestDto.from(friendship, requesterProfile);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(requestDtos);
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<List<SentFriendRequestDto>> getSentFriendRequests() {
        List<Friendship> requests = friendshipService.getPendingSentRequests();
        List<SentFriendRequestDto> requestDtos = requests.stream()
                .map(friendship -> {
                    Profile addresseeProfile = profileFacade.getProfileById(friendship.getAddresseeId());
                    return SentFriendRequestDto.from(friendship, addresseeProfile);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(requestDtos);
    }

    @PostMapping("/requests/{friendshipId}/accept")
    public ResponseEntity<FriendshipDto> acceptFriendRequest(@PathVariable String friendshipId) {
        Friendship friendship = friendshipService.acceptFriendRequest(FriendshipId.of(friendshipId));
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @PostMapping("/requests/{friendshipId}/decline")
    public ResponseEntity<FriendshipDto> declineFriendRequest(@PathVariable String friendshipId) {
        Friendship friendship = friendshipService.declineFriendRequest(FriendshipId.of(friendshipId));
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @DeleteMapping("/requests/{friendshipId}")
    public ResponseEntity<Void> cancelFriendRequest(@PathVariable String friendshipId) {
        friendshipService.cancelFriendRequest(FriendshipId.of(friendshipId));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{friendshipId}")
    public ResponseEntity<Void> removeFriend(@PathVariable String friendshipId) {
        friendshipService.removeFriend(FriendshipId.of(friendshipId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/block")
    public ResponseEntity<FriendshipDto> blockUser(@RequestBody BlockUserDto request) {

        ProfileId userToBlockId = ProfileId.of(request.userId());
        Friendship friendship = friendshipService.blockUser(userToBlockId);
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.from(friendship));
    }

    @DeleteMapping("/block/{friendshipId}")
    public ResponseEntity<Void> unblockUser(@PathVariable String friendshipId) {
        friendshipService.unblockUser(FriendshipId.of(friendshipId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<FriendshipDto> getFriendshipStatus(@PathVariable String userId) {

        ProfileId userProfileId = ProfileId.of(userId);
        Friendship friendship = friendshipService.getFriendshipWithUser(userProfileId);
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @GetMapping("/check/{userId}")
    public ResponseEntity<Boolean> areFriends(@PathVariable String userId) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();
        ProfileId otherUserId = ProfileId.of(userId);
        boolean areFriends = friendshipService.areFriends(currentUserId, otherUserId);
        return ResponseEntity.ok(areFriends);
    }
}
