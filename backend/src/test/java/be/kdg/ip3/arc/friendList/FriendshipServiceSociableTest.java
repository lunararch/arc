package be.kdg.ip3.arc.friendList;

import be.kdg.ip3.arc.friendList.application.FriendshipService;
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
import be.kdg.ip3.arc.profile.domain.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FriendshipService")
class FriendshipServiceSociableTest {

    private static final String CURRENT_USER_ID = "profile-current-user";
    private static final String OTHER_USER_ID = "profile-other-user";
    @Mock
    FriendshipRepository friendshipRepository;
    @Mock
    ProfileService profileService;
    FriendshipService friendshipService;
    @Captor
    ArgumentCaptor<Friendship> friendshipCaptor;

    @BeforeEach
    void setUp() {
        friendshipService = new FriendshipService(friendshipRepository, profileService);
    }

    private Profile createCurrentUserProfile() {
        return new Profile(
                ProfileId.of(CURRENT_USER_ID),
                "keycloak-current",
                "currentuser",
                "current@test.com",
                "Current User",
                "Current",
                "User",
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private Profile createOtherUserProfile() {
        return new Profile(
                ProfileId.of(OTHER_USER_ID),
                "keycloak-other",
                "otheruser",
                "other@test.com",
                "Other User",
                "Other",
                "User",
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private Friendship createPendingFriendship(String requesterId, String addresseeId) {
        return Friendship.createRequest(FriendshipId.generate(), requesterId, addresseeId);
    }

    private Friendship createAcceptedFriendship(String requesterId, String addresseeId) {
        return Friendship.reconstruct(
                FriendshipId.generate(),
                requesterId,
                addresseeId,
                FriendshipStatus.ACCEPTED,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now()
        );
    }

    private Friendship createBlockedFriendship(String requesterId, String addresseeId) {
        return Friendship.reconstruct(
                FriendshipId.generate(),
                requesterId,
                addresseeId,
                FriendshipStatus.BLOCKED,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now()
        );
    }

    @Nested
    @DisplayName("sendFriendRequest")
    class SendFriendRequestTests {

        @Test
        @DisplayName("with valid addressee creates pending friendship")
        void withValidAddressee_createsPendingFriendship() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.empty());
            when(friendshipRepository.save(any(Friendship.class))).thenAnswer(inv -> inv.getArgument(0));

            Friendship result = friendshipService.sendFriendRequest(OTHER_USER_ID);

            assertThat(result).isNotNull();
            assertThat(result.getRequesterId()).isEqualTo(CURRENT_USER_ID);
            assertThat(result.getAddresseeId()).isEqualTo(OTHER_USER_ID);
            assertThat(result.getStatus()).isEqualTo(FriendshipStatus.PENDING);

            verify(friendshipRepository).save(friendshipCaptor.capture());
            assertThat(friendshipCaptor.getValue().isPending()).isTrue();
        }

        @Test
        @DisplayName("to yourself throws exception")
        void toYourself_throwsException() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());

            assertThatThrownBy(() -> friendshipService.sendFriendRequest(CURRENT_USER_ID))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("Cannot send friend request to yourself");

            verify(friendshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("when already friends throws exception")
        void whenAlreadyFriends_throwsException() {
            Friendship existingFriendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.of(existingFriendship));

            assertThatThrownBy(() -> friendshipService.sendFriendRequest(OTHER_USER_ID))
                    .isInstanceOf(FriendRequestAlreadyExistsException.class)
                    .hasMessageContaining("already friends");

            verify(friendshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("when pending request exists throws exception")
        void whenPendingRequestExists_throwsException() {
            Friendship pendingFriendship = createPendingFriendship(CURRENT_USER_ID, OTHER_USER_ID);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.of(pendingFriendship));

            assertThatThrownBy(() -> friendshipService.sendFriendRequest(OTHER_USER_ID))
                    .isInstanceOf(FriendRequestAlreadyExistsException.class)
                    .hasMessageContaining("already exists");

            verify(friendshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("when user is blocked throws exception")
        void whenUserIsBlocked_throwsException() {
            Friendship blockedFriendship = createBlockedFriendship(CURRENT_USER_ID, OTHER_USER_ID);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.of(blockedFriendship));

            assertThatThrownBy(() -> friendshipService.sendFriendRequest(OTHER_USER_ID))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("Cannot send friend request to this user");

            verify(friendshipRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("acceptFriendRequest")
    class AcceptFriendRequestTests {

        @Test
        @DisplayName("with valid pending request accepts friendship")
        void withValidPendingRequest_acceptsFriendship() {
            Friendship pendingFriendship = createPendingFriendship(OTHER_USER_ID, CURRENT_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));
            when(friendshipRepository.save(any(Friendship.class))).thenAnswer(inv -> inv.getArgument(0));

            Friendship result = friendshipService.acceptFriendRequest(friendshipId);

            assertThat(result.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
            assertThat(result.isAccepted()).isTrue();

            verify(friendshipRepository).save(friendshipCaptor.capture());
            assertThat(friendshipCaptor.getValue().isAccepted()).isTrue();
        }

        @Test
        @DisplayName("when not addressee throws unauthorized exception")
        void whenNotAddressee_throwsUnauthorizedException() {
            Friendship pendingFriendship = createPendingFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));

            assertThatThrownBy(() -> friendshipService.acceptFriendRequest(friendshipId))
                    .isInstanceOf(FriendshipUnauthorizedException.class)
                    .hasMessageContaining("not authorized");

            verify(friendshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("when request not found throws exception")
        void whenRequestNotFound_throwsException() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById("non-existent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendshipService.acceptFriendRequest("non-existent"))
                    .isInstanceOf(FriendshipNotFoundException.class);

            verify(friendshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("when request not pending throws exception")
        void whenRequestNotPending_throwsException() {
            Friendship acceptedFriendship = createAcceptedFriendship(OTHER_USER_ID, CURRENT_USER_ID);
            String friendshipId = acceptedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(acceptedFriendship));

            assertThatThrownBy(() -> friendshipService.acceptFriendRequest(friendshipId))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("no longer pending");

            verify(friendshipRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("declineFriendRequest")
    class DeclineFriendRequestTests {

        @Test
        @DisplayName("with valid pending request declines friendship")
        void withValidPendingRequest_declinesFriendship() {
            Friendship pendingFriendship = createPendingFriendship(OTHER_USER_ID, CURRENT_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));
            when(friendshipRepository.save(any(Friendship.class))).thenAnswer(inv -> inv.getArgument(0));

            Friendship result = friendshipService.declineFriendRequest(friendshipId);

            assertThat(result.getStatus()).isEqualTo(FriendshipStatus.DECLINED);

            verify(friendshipRepository).save(friendshipCaptor.capture());
            assertThat(friendshipCaptor.getValue().getStatus()).isEqualTo(FriendshipStatus.DECLINED);
        }

        @Test
        @DisplayName("when not addressee throws unauthorized exception")
        void whenNotAddressee_throwsUnauthorizedException() {
            Friendship pendingFriendship = createPendingFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));

            assertThatThrownBy(() -> friendshipService.declineFriendRequest(friendshipId))
                    .isInstanceOf(FriendshipUnauthorizedException.class);

            verify(friendshipRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("cancelFriendRequest")
    class CancelFriendRequestTests {

        @Test
        @DisplayName("with valid pending request deletes friendship")
        void withValidPendingRequest_deletesFriendship() {
            Friendship pendingFriendship = createPendingFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));

            friendshipService.cancelFriendRequest(friendshipId);

            verify(friendshipRepository).delete(pendingFriendship);
        }

        @Test
        @DisplayName("when not requester throws unauthorized exception")
        void whenNotRequester_throwsUnauthorizedException() {
            Friendship pendingFriendship = createPendingFriendship(OTHER_USER_ID, CURRENT_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));

            assertThatThrownBy(() -> friendshipService.cancelFriendRequest(friendshipId))
                    .isInstanceOf(FriendshipUnauthorizedException.class);

            verify(friendshipRepository, never()).delete(any());
        }

        @Test
        @DisplayName("when request not pending throws exception")
        void whenRequestNotPending_throwsException() {
            Friendship acceptedFriendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = acceptedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(acceptedFriendship));

            assertThatThrownBy(() -> friendshipService.cancelFriendRequest(friendshipId))
                    .isInstanceOf(InvalidFriendshipOperationException.class);

            verify(friendshipRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("removeFriend")
    class RemoveFriendTests {

        @Test
        @DisplayName("with accepted friendship removes friend")
        void withAcceptedFriendship_removesFriend() {
            Friendship acceptedFriendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = acceptedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(acceptedFriendship));

            friendshipService.removeFriend(friendshipId);

            verify(friendshipRepository).delete(acceptedFriendship);
        }

        @Test
        @DisplayName("when user not involved throws unauthorized exception")
        void whenUserNotInvolved_throwsUnauthorizedException() {
            Friendship acceptedFriendship = createAcceptedFriendship("user-1", "user-2");
            String friendshipId = acceptedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(acceptedFriendship));

            assertThatThrownBy(() -> friendshipService.removeFriend(friendshipId))
                    .isInstanceOf(FriendshipUnauthorizedException.class);

            verify(friendshipRepository, never()).delete(any());
        }

        @Test
        @DisplayName("when friendship not accepted throws exception")
        void whenFriendshipNotAccepted_throwsException() {
            Friendship pendingFriendship = createPendingFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = pendingFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(pendingFriendship));

            assertThatThrownBy(() -> friendshipService.removeFriend(friendshipId))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("not an active friendship");

            verify(friendshipRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("blockUser")
    class BlockUserTests {

        @Test
        @DisplayName("with no existing friendship creates blocked friendship")
        void withNoExistingFriendship_createsBlockedFriendship() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.empty());
            when(friendshipRepository.save(any(Friendship.class))).thenAnswer(inv -> inv.getArgument(0));

            Friendship result = friendshipService.blockUser(OTHER_USER_ID);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);

            verify(friendshipRepository).save(friendshipCaptor.capture());
            assertThat(friendshipCaptor.getValue().isBlocked()).isTrue();
        }

        @Test
        @DisplayName("with existing friendship blocks it")
        void withExistingFriendship_blocksIt() {
            Friendship acceptedFriendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.of(acceptedFriendship));
            when(friendshipRepository.save(any(Friendship.class))).thenAnswer(inv -> inv.getArgument(0));

            Friendship result = friendshipService.blockUser(OTHER_USER_ID);

            assertThat(result.getStatus()).isEqualTo(FriendshipStatus.BLOCKED);
            verify(friendshipRepository).save(any(Friendship.class));
        }

        @Test
        @DisplayName("blocking yourself throws exception")
        void blockingYourself_throwsException() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());

            assertThatThrownBy(() -> friendshipService.blockUser(CURRENT_USER_ID))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("Cannot block yourself");

            verify(friendshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("when user already blocked throws exception")
        void whenUserAlreadyBlocked_throwsException() {
            Friendship blockedFriendship = createBlockedFriendship(CURRENT_USER_ID, OTHER_USER_ID);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.of(blockedFriendship));

            assertThatThrownBy(() -> friendshipService.blockUser(OTHER_USER_ID))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("already blocked");

            verify(friendshipRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("unblockUser")
    class UnblockUserTests {

        @Test
        @DisplayName("with blocked friendship removes block")
        void withBlockedFriendship_removesBlock() {
            Friendship blockedFriendship = createBlockedFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = blockedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(blockedFriendship));

            friendshipService.unblockUser(friendshipId);

            verify(friendshipRepository).delete(blockedFriendship);
        }

        @Test
        @DisplayName("when not the blocker throws unauthorized exception")
        void whenNotTheBlocker_throwsUnauthorizedException() {
            Friendship blockedFriendship = createBlockedFriendship(OTHER_USER_ID, CURRENT_USER_ID);
            String friendshipId = blockedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(blockedFriendship));

            assertThatThrownBy(() -> friendshipService.unblockUser(friendshipId))
                    .isInstanceOf(FriendshipUnauthorizedException.class);

            verify(friendshipRepository, never()).delete(any());
        }

        @Test
        @DisplayName("when friendship not blocked throws exception")
        void whenFriendshipNotBlocked_throwsException() {
            Friendship acceptedFriendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = acceptedFriendship.getId().id();

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(acceptedFriendship));

            assertThatThrownBy(() -> friendshipService.unblockUser(friendshipId))
                    .isInstanceOf(InvalidFriendshipOperationException.class)
                    .hasMessageContaining("not blocked");

            verify(friendshipRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("getFriends")
    class GetFriendsTests {

        @Test
        @DisplayName("returns accepted friendships for current user")
        void returnsAcceptedFriendshipsForCurrentUser() {
            Friendship friend1 = createAcceptedFriendship(CURRENT_USER_ID, "friend-1");
            Friendship friend2 = createAcceptedFriendship("friend-2", CURRENT_USER_ID);
            List<Friendship> friends = List.of(friend1, friend2);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findAcceptedFriendshipsByUserId(CURRENT_USER_ID)).thenReturn(friends);

            List<Friendship> result = friendshipService.getFriends();

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(Friendship::isAccepted);
        }

        @Test
        @DisplayName("returns empty list when no friends")
        void returnsEmptyListWhenNoFriends() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findAcceptedFriendshipsByUserId(CURRENT_USER_ID)).thenReturn(List.of());

            List<Friendship> result = friendshipService.getFriends();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getPendingFriendRequests")
    class GetPendingFriendRequestsTests {

        @Test
        @DisplayName("returns pending requests for current user")
        void returnsPendingRequestsForCurrentUser() {
            Friendship request1 = createPendingFriendship("user-1", CURRENT_USER_ID);
            Friendship request2 = createPendingFriendship("user-2", CURRENT_USER_ID);
            List<Friendship> requests = List.of(request1, request2);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findPendingRequestsForUser(CURRENT_USER_ID)).thenReturn(requests);

            List<Friendship> result = friendshipService.getPendingFriendRequests();

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(Friendship::isPending);
        }
    }

    @Nested
    @DisplayName("getSentFriendRequests")
    class GetSentFriendRequestsTests {

        @Test
        @DisplayName("returns sent requests by current user")
        void returnsSentRequestsByCurrentUser() {
            Friendship request1 = createPendingFriendship(CURRENT_USER_ID, "user-1");
            Friendship request2 = createPendingFriendship(CURRENT_USER_ID, "user-2");
            List<Friendship> requests = List.of(request1, request2);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findSentPendingRequestsByUser(CURRENT_USER_ID)).thenReturn(requests);

            List<Friendship> result = friendshipService.getSentFriendRequests();

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(f -> f.getRequesterId().equals(CURRENT_USER_ID));
        }
    }

    @Nested
    @DisplayName("getFriendshipWithUser")
    class GetFriendshipWithUserTests {

        @Test
        @DisplayName("returns friendship when exists")
        void returnsFriendshipWhenExists() {
            Friendship friendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);

            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.of(friendship));

            Optional<Friendship> result = friendshipService.getFriendshipWithUser(OTHER_USER_ID);

            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(friendship);
        }

        @Test
        @DisplayName("returns empty when no friendship exists")
        void returnsEmptyWhenNoFriendshipExists() {
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.empty());

            Optional<Friendship> result = friendshipService.getFriendshipWithUser(OTHER_USER_ID);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getFriendshipById")
    class GetFriendshipByIdTests {

        @Test
        @DisplayName("returns friendship when exists")
        void returnsFriendshipWhenExists() {
            Friendship friendship = createAcceptedFriendship(CURRENT_USER_ID, OTHER_USER_ID);
            String friendshipId = friendship.getId().id();

            when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(friendship));

            Friendship result = friendshipService.getFriendshipById(friendshipId);

            assertThat(result).isEqualTo(friendship);
        }

        @Test
        @DisplayName("throws exception when not found")
        void throwsExceptionWhenNotFound() {
            when(friendshipRepository.findById("non-existent")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendshipService.getFriendshipById("non-existent"))
                    .isInstanceOf(FriendshipNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("areFriends")
    class AreFriendsTests {

        @Test
        @DisplayName("returns true when accepted friendship exists")
        void returnsTrueWhenAcceptedFriendshipExists() {
            Friendship acceptedFriendship = createAcceptedFriendship("user-1", "user-2");

            when(friendshipRepository.findFriendshipBetweenUsers("user-1", "user-2"))
                    .thenReturn(Optional.of(acceptedFriendship));

            boolean result = friendshipService.areFriends("user-1", "user-2");

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("returns false when no friendship exists")
        void returnsFalseWhenNoFriendshipExists() {
            when(friendshipRepository.findFriendshipBetweenUsers("user-1", "user-2"))
                    .thenReturn(Optional.empty());

            boolean result = friendshipService.areFriends("user-1", "user-2");

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("returns false when friendship is pending")
        void returnsFalseWhenFriendshipIsPending() {
            Friendship pendingFriendship = createPendingFriendship("user-1", "user-2");

            when(friendshipRepository.findFriendshipBetweenUsers("user-1", "user-2"))
                    .thenReturn(Optional.of(pendingFriendship));

            boolean result = friendshipService.areFriends("user-1", "user-2");

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("sendFriendRequestByUsername")
    class SendFriendRequestByUsernameTests {

        @Test
        @DisplayName("finds profile and sends request")
        void findsProfileAndSendsRequest() {
            Profile otherProfile = createOtherUserProfile();

            when(profileService.getProfileByUsername("otheruser")).thenReturn(otherProfile);
            when(profileService.getCurrentProfile()).thenReturn(createCurrentUserProfile());
            when(friendshipRepository.findFriendshipBetweenUsers(CURRENT_USER_ID, OTHER_USER_ID))
                    .thenReturn(Optional.empty());
            when(friendshipRepository.save(any(Friendship.class))).thenAnswer(inv -> inv.getArgument(0));

            Friendship result = friendshipService.sendFriendRequestByUsername("otheruser");

            assertThat(result).isNotNull();
            assertThat(result.getAddresseeId()).isEqualTo(OTHER_USER_ID);

            verify(profileService).getProfileByUsername("otheruser");
            verify(friendshipRepository).save(any(Friendship.class));
        }
    }
}
