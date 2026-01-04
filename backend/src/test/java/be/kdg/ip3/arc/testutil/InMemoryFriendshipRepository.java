package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipRepository;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryFriendshipRepository implements FriendshipRepository {

    private final Map<String, Friendship> friendships = new ConcurrentHashMap<>();

    @Override
    public Friendship save(Friendship friendship) {
        friendships.put(friendship.getId().id(), friendship);
        return friendship;
    }

    @Override
    public Optional<Friendship> findById(FriendshipId id) {
        return Optional.ofNullable(friendships.get(id.id()));
    }

    @Override
    public void delete(Friendship friendship) {
        friendships.remove(friendship.getId().id());
    }

    @Override
    public Optional<Friendship> findFriendshipBetweenUsers(ProfileId userId1, ProfileId userId2) {
        return friendships.values().stream()
                .filter(f -> (f.getRequesterId().equals(userId1) && f.getAddresseeId().equals(userId2))
                        || (f.getRequesterId().equals(userId2) && f.getAddresseeId().equals(userId1)))
                .findFirst();
    }

    @Override
    public List<Friendship> findAllByUserId(ProfileId userId) {
        return friendships.values().stream()
                .filter(f -> f.getRequesterId().equals(userId) || f.getAddresseeId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findAcceptedFriendshipsByUserId(ProfileId userId) {
        return friendships.values().stream()
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .filter(f -> f.getRequesterId().equals(userId) || f.getAddresseeId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findPendingRequestsForUser(ProfileId userId) {
        return friendships.values().stream()
                .filter(f -> f.getStatus() == FriendshipStatus.PENDING)
                .filter(f -> f.getAddresseeId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findSentPendingRequestsByUser(ProfileId userId) {
        return friendships.values().stream()
                .filter(f -> f.getStatus() == FriendshipStatus.PENDING)
                .filter(f -> f.getRequesterId().equals(userId))
                .collect(Collectors.toList());
    }

    public void clear() {
        friendships.clear();
    }

    public int count() {
        return friendships.size();
    }

    public List<Friendship> findAll() {
        return new ArrayList<>(friendships.values());
    }
}
