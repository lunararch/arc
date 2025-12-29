package be.kdg.ip3.arc.lobby.api.dto;

import be.kdg.ip3.arc.lobby.domain.InviteStatus;
import be.kdg.ip3.arc.lobby.domain.LobbyInvite;

public record LobbyInviteDto(
        String id,
        String lobbyId,
        String senderId,
        String senderUsername,
        String senderDisplayName,
        String senderAvatarUrl,
        String inviteeId,
        String inviteeUsername,
        String inviteeDisplayName,
        String inviteeAvatarUrl,
        String gameName,
        String lobbyName,
        InviteStatus status,
        String createdAt
) {
    public static LobbyInviteDto from(LobbyInvite invite) {
        return new LobbyInviteDto(
                invite.getId().id(),
                invite.getLobbyId().id(),
                invite.getSenderId().id(),
                null, null, null,
                invite.getInviteeId().id(),
                null, null, null,
                null, null,
                invite.getStatus(),
                invite.getCreatedAt().dateTime().toString()
        );
    }

    public static LobbyInviteDto withDetails(LobbyInvite invite,
                                             String senderUsername, String senderDisplayName, String senderAvatarUrl,
                                             String inviteeUsername, String inviteeDisplayName, String inviteeAvatarUrl,
                                             String gameName, String lobbyName) {
        return new LobbyInviteDto(
                invite.getId().id(),
                invite.getLobbyId().id(),
                invite.getSenderId().id(),
                senderUsername, senderDisplayName, senderAvatarUrl,
                invite.getInviteeId().id(),
                inviteeUsername, inviteeDisplayName, inviteeAvatarUrl,
                gameName, lobbyName,
                invite.getStatus(),
                invite.getCreatedAt().dateTime().toString()
        );
    }
}
