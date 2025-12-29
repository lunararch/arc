package be.kdg.ip3.arc.lobby.domain;

import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.lobby.shared.LobbyInviteId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LobbyInviteRepository {

    LobbyInvite save(LobbyInvite invite);

    Optional<LobbyInvite> findById(LobbyInviteId id);

    List<LobbyInvite> findByInviteeIdAndStatus(ProfileId inviteeId, InviteStatus status);

    List<LobbyInvite> findByLobbyIdAndStatus(LobbyId lobbyId, InviteStatus status);

    boolean existsByLobbyIdAndInviteeIdAndStatus(LobbyId lobbyId, ProfileId inviteeId, InviteStatus status);

    void delete(LobbyInvite invite);

    int countPendingByInviteeId(ProfileId inviteeId);
}
