package be.kdg.ip3.arc.friendList.infrastructure;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipRepository;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.friendList.infrastructure.jpa.JpaFriendshipEntity;
import be.kdg.ip3.arc.friendList.infrastructure.jpa.JpaFriendshipRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbFriendshipRepository implements FriendshipRepository {

    private final JpaFriendshipRepository jpaFriendshipRepository;

    public DbFriendshipRepository(JpaFriendshipRepository jpaFriendshipRepository) {
        this.jpaFriendshipRepository = jpaFriendshipRepository;
    }

    @Override
    public Friendship save(Friendship friendship) {
        JpaFriendshipEntity entity = JpaFriendshipEntity.fromDomain(friendship);
        return jpaFriendshipRepository.save(entity).toDomain();
    }

    @Override
    public Optional<Friendship> findById(String friendshipId) {
        return jpaFriendshipRepository.findById(friendshipId).map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public Optional<Friendship> findByRequesterIdAndAddresseeId(String requesterId, String addresseeId) {
        return jpaFriendshipRepository.findByRequesterIdAndAddresseeId(requesterId, addresseeId)
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public Optional<Friendship> findFriendshipBetweenUsers(String userId1, String userId2) {
        return jpaFriendshipRepository.findFriendshipBetweenUsers(userId1, userId2)
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public List<Friendship> findAllByUserId(String userId) {
        return jpaFriendshipRepository.findAllByUserId(userId).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findAcceptedFriendshipsByUserId(String userId) {
        return jpaFriendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findPendingRequestsForUser(String userId) {
        return jpaFriendshipRepository.findPendingRequestsForUser(userId).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findSentPendingRequestsByUser(String userId) {
        return jpaFriendshipRepository.findSentPendingRequestsByUser(userId).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Friendship friendship) {
        JpaFriendshipEntity entity = JpaFriendshipEntity.fromDomain(friendship);
        jpaFriendshipRepository.delete(entity);
    }

    @Override
    public boolean existsFriendshipBetweenUsers(String userId1, String userId2) {
        return jpaFriendshipRepository.existsFriendshipBetweenUsers(userId1, userId2);
    }
}
