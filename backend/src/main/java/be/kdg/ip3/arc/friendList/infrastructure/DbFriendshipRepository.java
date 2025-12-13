package be.kdg.ip3.arc.friendList.infrastructure;

import be.kdg.ip3.arc.friendList.domain.Friendship;
import be.kdg.ip3.arc.friendList.domain.FriendshipRepository;
import be.kdg.ip3.arc.friendList.domain.FriendshipStatus;
import be.kdg.ip3.arc.friendList.infrastructure.jpa.JpaFriendshipEntity;
import be.kdg.ip3.arc.friendList.infrastructure.jpa.JpaFriendshipRepository;
import be.kdg.ip3.arc.friendList.shared.FriendshipId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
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
    public Optional<Friendship> findById(FriendshipId friendshipId) {
        return jpaFriendshipRepository.findById(friendshipId.id()).map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public Optional<Friendship> findByRequesterIdAndAddresseeId(ProfileId requesterId, ProfileId addresseeId) {
        return jpaFriendshipRepository.findByRequesterIdAndAddresseeId(requesterId.id(), addresseeId.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public Optional<Friendship> findFriendshipBetweenUsers(ProfileId userId1, ProfileId userId2) {
        return jpaFriendshipRepository.findFriendshipBetweenUsers(userId1.id(), userId2.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public List<Friendship> findAllByUserId(ProfileId userId) {
        return jpaFriendshipRepository.findAllByUserId(userId.id()).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findAcceptedFriendshipsByUserId(ProfileId userId) {
        return jpaFriendshipRepository.findByUserIdAndStatus(userId.id(), FriendshipStatus.ACCEPTED).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findPendingRequestsForUser(ProfileId userId) {
        return jpaFriendshipRepository.findPendingRequestsForUser(userId.id()).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Friendship> findSentPendingRequestsByUser(ProfileId userId) {
        return jpaFriendshipRepository.findSentPendingRequestsByUser(userId.id()).stream()
                .map(JpaFriendshipEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Friendship friendship) {
        JpaFriendshipEntity entity = JpaFriendshipEntity.fromDomain(friendship);
        jpaFriendshipRepository.delete(entity);
    }

    @Override
    public boolean existsFriendshipBetweenUsers(ProfileId userId1, ProfileId userId2) {
        return jpaFriendshipRepository.existsFriendshipBetweenUsers(userId1.id(), userId2.id());
    }
}
