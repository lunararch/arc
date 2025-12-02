package be.kdg.ip3.arc.friendList.api;

import be.kdg.ip3.arc.friendList.api.dto.*;
import be.kdg.ip3.arc.friendList.application.FriendshipService;
import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendshipService friendshipService;
    private final ProfileService profileService;

    public FriendController(FriendshipService friendshipService, ProfileService profileService) {
        this.friendshipService = friendshipService;
        this.profileService = profileService;
    }

    @GetMapping
    public ResponseEntity<List<FriendWithProfileDto>> getFriends() {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();

        List<Friendship> friendships = friendshipService.getFriends();
        List<FriendWithProfileDto> friends = friendships.stream()
                .map(friendship -> {
                    String friendId = friendship.getOtherUserId(currentUserId);
                    Profile friendProfile = profileService.getProfileById(friendId);
                    return FriendWithProfileDto.from(friendship, friendProfile);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(friends);
    }

    @PostMapping("/request")
    public ResponseEntity<FriendshipDto> sendFriendRequest(@RequestBody SendFriendRequestDto request) {
        Friendship friendship = friendshipService.sendFriendRequest(request.addresseeId());
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.from(friendship));
    }

    @PostMapping("/request/username")
    public ResponseEntity<FriendshipDto> sendFriendRequestByUsername(@RequestBody SendFriendRequestByUsernameDto request) {
        Friendship friendship = friendshipService.sendFriendRequestByUsername(request.username());
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.from(friendship));
    }

    @GetMapping("/requests/received")
    public ResponseEntity<List<FriendRequestDto>> getPendingFriendRequests() {
        List<Friendship> requests = friendshipService.getPendingFriendRequests();
        List<FriendRequestDto> requestDtos = requests.stream()
                .map(friendship -> {
                    Profile requesterProfile = profileService.getProfileById(friendship.getRequesterId());
                    return FriendRequestDto.from(friendship, requesterProfile);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(requestDtos);
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<List<SentFriendRequestDto>> getSentFriendRequests() {
        List<Friendship> requests = friendshipService.getSentFriendRequests();
        List<SentFriendRequestDto> requestDtos = requests.stream()
                .map(friendship -> {
                    Profile addresseeProfile = profileService.getProfileById(friendship.getAddresseeId());
                    return SentFriendRequestDto.from(friendship, addresseeProfile);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(requestDtos);
    }

    @PostMapping("/requests/{friendshipId}/accept")
    public ResponseEntity<FriendshipDto> acceptFriendRequest(@PathVariable String friendshipId) {
        Friendship friendship = friendshipService.acceptFriendRequest(friendshipId);
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @PostMapping("/requests/{friendshipId}/decline")
    public ResponseEntity<FriendshipDto> declineFriendRequest(@PathVariable String friendshipId) {
        Friendship friendship = friendshipService.declineFriendRequest(friendshipId);
        return ResponseEntity.ok(FriendshipDto.from(friendship));
    }

    @DeleteMapping("/requests/{friendshipId}")
    public ResponseEntity<Void> cancelFriendRequest(@PathVariable String friendshipId) {
        friendshipService.cancelFriendRequest(friendshipId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{friendshipId}")
    public ResponseEntity<Void> removeFriend(@PathVariable String friendshipId) {
        friendshipService.removeFriend(friendshipId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/block")
    public ResponseEntity<FriendshipDto> blockUser(@RequestBody BlockUserDto request) {
        Friendship friendship = friendshipService.blockUser(request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(FriendshipDto.from(friendship));
    }

    @DeleteMapping("/block/{friendshipId}")
    public ResponseEntity<Void> unblockUser(@PathVariable String friendshipId) {
        friendshipService.unblockUser(friendshipId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<FriendshipDto> getFriendshipStatus(@PathVariable String userId) {
        Optional<Friendship> friendship = friendshipService.getFriendshipWithUser(userId);
        return friendship
                .map(f -> ResponseEntity.ok(FriendshipDto.from(f)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/check/{userId}")
    public ResponseEntity<Boolean> areFriends(@PathVariable String userId) {
        Profile currentProfile = profileService.getCurrentProfile();
        String currentUserId = currentProfile.getId().id();
        boolean areFriends = friendshipService.areFriends(currentUserId, userId);
        return ResponseEntity.ok(areFriends);
    }
}
