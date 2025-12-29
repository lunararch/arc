package be.kdg.ip3.arc.lobby.infrastructure.lobby;

import be.kdg.ip3.arc.lobby.domain.InviteStatus;
import be.kdg.ip3.arc.lobby.domain.LobbyInvite;
import be.kdg.ip3.arc.lobby.domain.LobbyInviteRepository;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyInviteEntity;
import be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa.JpaLobbyInviteRepository;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.lobby.shared.LobbyInviteId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbLobbyInviteRepository implements LobbyInviteRepository {

    private final JpaLobbyInviteRepository jpaRepository;

    public DbLobbyInviteRepository(JpaLobbyInviteRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public LobbyInvite save(LobbyInvite invite) {
        JpaLobbyInviteEntity entity = JpaLobbyInviteEntity.fromDomain(invite);
        JpaLobbyInviteEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public Optional<LobbyInvite> findById(LobbyInviteId id) {
        return jpaRepository.findById(id.id()).map(JpaLobbyInviteEntity::toDomain);
    }

    @Override
    public List<LobbyInvite> findByInviteeIdAndStatus(ProfileId inviteeId, InviteStatus status) {
        return jpaRepository.findByInviteeIdAndStatus(inviteeId.id(), status)
                .stream()
                .map(JpaLobbyInviteEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<LobbyInvite> findByLobbyIdAndStatus(LobbyId lobbyId, InviteStatus status) {
        return jpaRepository.findByLobbyIdAndStatus(lobbyId.id(), status)
                .stream()
                .map(JpaLobbyInviteEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByLobbyIdAndInviteeIdAndStatus(LobbyId lobbyId, ProfileId inviteeId, InviteStatus status) {
        return jpaRepository.existsByLobbyIdAndInviteeIdAndStatus(lobbyId.id(), inviteeId.id(), status);
    }

    @Override
    public void delete(LobbyInvite invite) {
        jpaRepository.deleteById(invite.getId().id());
    }

    @Override
    public int countPendingByInviteeId(ProfileId inviteeId) {
        return jpaRepository.countPendingByInviteeId(inviteeId.id());
    }
}
