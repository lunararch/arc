package be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa;

import be.kdg.ip3.arc.lobby.domain.InviteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaLobbyInviteRepository extends JpaRepository<JpaLobbyInviteEntity, String> {

    List<JpaLobbyInviteEntity> findByInviteeIdAndStatus(String inviteeId, InviteStatus status);

    List<JpaLobbyInviteEntity> findByLobbyIdAndStatus(String lobbyId, InviteStatus status);

    boolean existsByLobbyIdAndInviteeIdAndStatus(String lobbyId, String inviteeId, InviteStatus status);

    @Query("SELECT COUNT(i) FROM JpaLobbyInviteEntity i WHERE i.inviteeId = :inviteeId AND i.status = 'PENDING'")
    int countPendingByInviteeId(@Param("inviteeId") String inviteeId);
}
