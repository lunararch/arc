package be.kdg.ip3.arc.lobby.infrastructure.lobby.jpa;

import be.kdg.ip3.arc.lobby.domain.InviteStatus;
import be.kdg.ip3.arc.lobby.domain.LobbyInvite;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.lobby.shared.LobbyInviteId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "lobby_invites",
        indexes = {
                @Index(name = "idx_invite_lobby_id", columnList = "lobby_id"),
                @Index(name = "idx_invite_invitee_id", columnList = "invitee_id"),
                @Index(name = "idx_invite_status", columnList = "status")
        })
@Getter
public class JpaLobbyInviteEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "lobby_id", nullable = false, length = 50)
    private String lobbyId;

    @Column(name = "sender_id", nullable = false, length = 50)
    private String senderId;

    @Column(name = "invitee_id", nullable = false, length = 50)
    private String inviteeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InviteStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    protected JpaLobbyInviteEntity() {
    } // for JPA

    public JpaLobbyInviteEntity(String id, String lobbyId, String senderId, String inviteeId,
                                InviteStatus status, LocalDateTime createdAt, LocalDateTime respondedAt) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.senderId = senderId;
        this.inviteeId = inviteeId;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public static JpaLobbyInviteEntity fromDomain(LobbyInvite invite) {
        return new JpaLobbyInviteEntity(
                invite.getId().id(),
                invite.getLobbyId().id(),
                invite.getSenderId().id(),
                invite.getInviteeId().id(),
                invite.getStatus(),
                invite.getCreatedAt().dateTime(),
                invite.getRespondedAt() != null ? invite.getRespondedAt().dateTime() : null
        );
    }

    public LobbyInvite toDomain() {
        return LobbyInvite.reconstruct(
                LobbyInviteId.of(this.id),
                LobbyId.of(this.lobbyId),
                ProfileId.of(this.senderId),
                ProfileId.of(this.inviteeId),
                this.status,
                ArcDateTime.of(this.createdAt),
                this.respondedAt != null ? ArcDateTime.of(this.respondedAt) : null
        );
    }
}
