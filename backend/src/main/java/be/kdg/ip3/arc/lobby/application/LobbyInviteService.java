package be.kdg.ip3.arc.lobby.application;

import be.kdg.ip3.arc.friendList.shared.FriendshipFacade;
import be.kdg.ip3.arc.lobby.domain.*;
import be.kdg.ip3.arc.lobby.exceptions.InviteAlreadyExistsException;
import be.kdg.ip3.arc.lobby.exceptions.InviteNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.NotFriendsException;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.lobby.shared.LobbyInviteId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LobbyInviteService {

    private static final Logger log = LoggerFactory.getLogger(LobbyInviteService.class);

    private final LobbyInviteRepository inviteRepository;
    private final LobbyRepository lobbyRepository;
    private final LobbyService lobbyService;
    private final ProfileFacade profileFacade;
    private final FriendshipFacade friendshipFacade;

    public LobbyInviteService(LobbyInviteRepository inviteRepository,
                              LobbyRepository lobbyRepository,
                              LobbyService lobbyService,
                              ProfileFacade profileFacade,
                              FriendshipFacade friendshipFacade) {
        this.inviteRepository = inviteRepository;
        this.lobbyRepository = lobbyRepository;
        this.lobbyService = lobbyService;
        this.profileFacade = profileFacade;
        this.friendshipFacade = friendshipFacade;
    }

    public LobbyInvite sendInvite(LobbyId lobbyId, ProfileId inviteeId) {
        Profile sender = getCurrentProfile();
        ProfileId senderId = sender.getId();

        log.debug("Sending invite - Sender ID: {}, Invitee ID: {}, Lobby ID: {}",
                senderId.id(), inviteeId.id(), lobbyId.id());

        Lobby lobby = lobbyRepository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException("Lobby not found: " + lobbyId.id()));

        log.debug("Lobby found - Status: {}, Participants: {}",
                lobby.getStatus(), lobby.getParticipantIds().stream()
                        .map(ProfileId::id)
                        .toList());

        if (lobby.getStatus() != LobbyStatus.WAITING && lobby.getStatus() != LobbyStatus.FULL) {
            throw new IllegalStateException("Cannot invite to a lobby that is not waiting for players");
        }

        if (!lobby.getParticipantIds().contains(senderId)) {
            log.error("Sender {} not in lobby. Participants: {}",
                    senderId.id(),
                    lobby.getParticipantIds().stream().map(ProfileId::id).toList());
            throw new IllegalStateException("You must be in the lobby to invite others");
        }

        if (lobby.getParticipantIds().size() >= lobby.getMaxPlayers()) {
            throw new IllegalStateException("Lobby is full, cannot invite more players");
        }

        if (lobby.getParticipantIds().contains(inviteeId)) {
            throw new IllegalStateException("User is already in the lobby");
        }

        if (!friendshipFacade.areFriends(senderId, inviteeId)) {
            throw new NotFriendsException("You can only invite friends to a lobby");
        }

        if (inviteRepository.existsByLobbyIdAndInviteeIdAndStatus(lobbyId, inviteeId, InviteStatus.PENDING)) {
            throw new InviteAlreadyExistsException("An invite is already pending for this user");
        }

        LobbyInvite invite = LobbyInvite.create(lobbyId, senderId, inviteeId);
        LobbyInvite saved = inviteRepository.save(invite);

        log.info("User {} invited {} to lobby {}", sender.getUsername(), inviteeId.id(), lobbyId.id());
        return saved;
    }

    public Lobby acceptInvite(LobbyInviteId inviteId) {
        Profile currentProfile = getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        LobbyInvite invite = inviteRepository.findById(inviteId)
                .orElseThrow(() -> new InviteNotFoundException("Invite not found: " + inviteId.id()));

        if (!invite.getInviteeId().equals(currentUserId)) {
            throw new IllegalStateException("You are not the invitee of this invite");
        }

        if (!invite.isPending()) {
            throw new IllegalStateException("Invite is no longer pending");
        }

        Lobby lobby = lobbyRepository.findById(invite.getLobbyId())
                .orElseThrow(() -> {
                    invite.expire();
                    inviteRepository.save(invite);
                    return new LobbyNotFoundException("Lobby no longer exists");
                });

        if (lobby.getStatus() != LobbyStatus.WAITING && lobby.getStatus() != LobbyStatus.FULL) {
            invite.expire();
            inviteRepository.save(invite);
            throw new IllegalStateException("Lobby is no longer accepting players");
        }

        if (lobby.getParticipantIds().size() >= lobby.getMaxPlayers()) {
            invite.expire();
            inviteRepository.save(invite);
            throw new IllegalStateException("Lobby is full");
        }

        invite.accept();
        inviteRepository.save(invite);

        Lobby updatedLobby = lobbyService.joinLobby(invite.getLobbyId(), currentUserId);

        log.info("User {} accepted invite to lobby {}", currentProfile.getUsername(), lobby.getLobbyId().id());
        return updatedLobby;
    }

    public void declineInvite(LobbyInviteId inviteId) {
        Profile currentProfile = getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        LobbyInvite invite = inviteRepository.findById(inviteId)
                .orElseThrow(() -> new InviteNotFoundException("Invite not found: " + inviteId.id()));

        if (!invite.getInviteeId().equals(currentUserId)) {
            throw new IllegalStateException("You are not the invitee of this invite");
        }

        if (!invite.isPending()) {
            throw new IllegalStateException("Invite is no longer pending");
        }

        invite.decline();
        inviteRepository.save(invite);

        log.info("User {} declined invite to lobby {}", currentProfile.getUsername(), invite.getLobbyId().id());
    }

    @Transactional(readOnly = true)
    public List<LobbyInvite> getMyPendingInvites() {
        Profile currentProfile = getCurrentProfile();
        return inviteRepository.findByInviteeIdAndStatus(currentProfile.getId(), InviteStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<LobbyInvite> getPendingInvitesForLobby(LobbyId lobbyId) {
        return inviteRepository.findByLobbyIdAndStatus(lobbyId, InviteStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public int getPendingInviteCount() {
        Profile currentProfile = getCurrentProfile();
        return inviteRepository.countPendingByInviteeId(currentProfile.getId());
    }

    public void cancelInvite(LobbyInviteId inviteId) {
        Profile currentProfile = getCurrentProfile();
        ProfileId currentUserId = currentProfile.getId();

        LobbyInvite invite = inviteRepository.findById(inviteId)
                .orElseThrow(() -> new InviteNotFoundException("Invite not found: " + inviteId.id()));

        if (!invite.getSenderId().equals(currentUserId)) {
            throw new IllegalStateException("You are not the sender of this invite");
        }

        if (!invite.isPending()) {
            throw new IllegalStateException("Invite is no longer pending");
        }

        inviteRepository.delete(invite);
        log.info("User {} cancelled invite {} to lobby {}",
                currentProfile.getUsername(), inviteId.id(), invite.getLobbyId().id());
    }

    private Profile getCurrentProfile() {
        return profileFacade.getCurrentProfile();
    }
}
