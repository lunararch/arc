package be.kdg.ip3.arc.lobby.domain;

import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.lobby.shared.LobbyInviteId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Getter
@Entity
public class LobbyInvite {

    private final LobbyInviteId id;
    private final LobbyId lobbyId;
    private final ProfileId senderId;
    private final ProfileId inviteeId;
    private final ArcDateTime createdAt;
    private InviteStatus status;
    private ArcDateTime respondedAt;

    private LobbyInvite(LobbyInviteId id, LobbyId lobbyId, ProfileId senderId,
                        ProfileId inviteeId, InviteStatus status,
                        ArcDateTime createdAt, ArcDateTime respondedAt) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.senderId = senderId;
        this.inviteeId = inviteeId;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public static LobbyInvite create(LobbyId lobbyId, ProfileId senderId, ProfileId inviteeId) {
        if (lobbyId == null) {
            throw new IllegalArgumentException("Lobby ID cannot be null");
        }
        if (senderId == null) {
            throw new IllegalArgumentException("Sender ID cannot be null");
        }
        if (inviteeId == null) {
            throw new IllegalArgumentException("Invitee ID cannot be null");
        }
        if (senderId.equals(inviteeId)) {
            throw new IllegalArgumentException("Cannot invite yourself");
        }

        return new LobbyInvite(
                LobbyInviteId.generate(),
                lobbyId,
                senderId,
                inviteeId,
                InviteStatus.PENDING,
                ArcDateTime.now(),
                null
        );
    }

    public static LobbyInvite reconstruct(LobbyInviteId id, LobbyId lobbyId, ProfileId senderId,
                                          ProfileId inviteeId, InviteStatus status,
                                          ArcDateTime createdAt, ArcDateTime respondedAt) {
        return new LobbyInvite(id, lobbyId, senderId, inviteeId, status, createdAt, respondedAt);
    }

    public void accept() {
        if (this.status != InviteStatus.PENDING) {
            throw new IllegalStateException("Cannot accept an invite that is not pending");
        }
        this.status = InviteStatus.ACCEPTED;
        this.respondedAt = ArcDateTime.now();
    }

    public void decline() {
        if (this.status != InviteStatus.PENDING) {
            throw new IllegalStateException("Cannot decline an invite that is not pending");
        }
        this.status = InviteStatus.DECLINED;
        this.respondedAt = ArcDateTime.now();
    }

    public void expire() {
        if (this.status != InviteStatus.PENDING) {
            throw new IllegalStateException("Cannot expire an invite that is not pending");
        }
        this.status = InviteStatus.EXPIRED;
        this.respondedAt = ArcDateTime.now();
    }

    public boolean isPending() {
        return this.status == InviteStatus.PENDING;
    }
}
