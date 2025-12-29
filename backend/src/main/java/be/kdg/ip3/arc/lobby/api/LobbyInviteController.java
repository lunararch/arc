package be.kdg.ip3.arc.lobby.api;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.lobby.api.dto.LobbyDTO;
import be.kdg.ip3.arc.lobby.api.dto.LobbyInviteDto;
import be.kdg.ip3.arc.lobby.api.dto.SendInviteRequest;
import be.kdg.ip3.arc.lobby.application.LobbyInviteService;
import be.kdg.ip3.arc.lobby.domain.Lobby;
import be.kdg.ip3.arc.lobby.domain.LobbyInvite;
import be.kdg.ip3.arc.lobby.domain.LobbyRepository;
import be.kdg.ip3.arc.lobby.exceptions.InviteAlreadyExistsException;
import be.kdg.ip3.arc.lobby.exceptions.InviteNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.LobbyNotFoundException;
import be.kdg.ip3.arc.lobby.exceptions.NotFriendsException;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.lobby.shared.LobbyInviteId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lobby")
public class LobbyInviteController {

    private final LobbyInviteService inviteService;
    private final ProfileFacade profileFacade;
    private final LobbyRepository lobbyRepository;
    private final GameRepository gameRepository;

    public LobbyInviteController(LobbyInviteService inviteService,
                                 ProfileFacade profileFacade,
                                 LobbyRepository lobbyRepository,
                                 GameRepository gameRepository) {
        this.inviteService = inviteService;
        this.profileFacade = profileFacade;
        this.lobbyRepository = lobbyRepository;
        this.gameRepository = gameRepository;
    }

    @PostMapping("/{lobbyId}/invite")
    public ResponseEntity<?> sendInvite(
            @PathVariable String lobbyId,
            @Valid @RequestBody SendInviteRequest request) {
        try {
            LobbyInvite invite = inviteService.sendInvite(
                    LobbyId.of(lobbyId),
                    ProfileId.of(request.inviteeId())
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(invite));
        } catch (InviteAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (NotFriendsException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));
        } catch (LobbyNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/invites/pending")
    public ResponseEntity<List<LobbyInviteDto>> getMyPendingInvites() {
        List<LobbyInvite> invites = inviteService.getMyPendingInvites();
        List<LobbyInviteDto> dtos = invites.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/invites/count")
    public ResponseEntity<Map<String, Integer>> getPendingInviteCount() {
        int count = inviteService.getPendingInviteCount();
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/{lobbyId}/invites")
    public ResponseEntity<List<LobbyInviteDto>> getLobbyInvites(@PathVariable String lobbyId) {
        List<LobbyInvite> invites = inviteService.getPendingInvitesForLobby(LobbyId.of(lobbyId));
        List<LobbyInviteDto> dtos = invites.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/invites/{inviteId}/accept")
    public ResponseEntity<?> acceptInvite(@PathVariable String inviteId) {
        try {
            Lobby lobby = inviteService.acceptInvite(LobbyInviteId.of(inviteId));
            return ResponseEntity.ok(LobbyDTO.from(lobby));
        } catch (InviteNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (LobbyNotFoundException e) {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/invites/{inviteId}/decline")
    public ResponseEntity<?> declineInvite(@PathVariable String inviteId) {
        try {
            inviteService.declineInvite(LobbyInviteId.of(inviteId));
            return ResponseEntity.ok(Map.of("message", "Invite declined"));
        } catch (InviteNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/invites/{inviteId}")
    public ResponseEntity<?> cancelInvite(@PathVariable String inviteId) {
        try {
            inviteService.cancelInvite(LobbyInviteId.of(inviteId));
            return ResponseEntity.ok(Map.of("message", "Invite cancelled"));
        } catch (InviteNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private LobbyInviteDto toDto(LobbyInvite invite) {
        Profile sender = profileFacade.getProfileById(invite.getSenderId());
        Profile invitee = profileFacade.getProfileById(invite.getInviteeId());

        Lobby lobby = lobbyRepository.findById(invite.getLobbyId()).orElse(null);
        String lobbyName = lobby != null ? lobby.getName() : "Unknown";
        String gameName = "Unknown";
        if (lobby != null) {
            gameName = gameRepository.findById(lobby.getGameId())
                    .map(Game::getName)
                    .orElse("Unknown");
        }

        return LobbyInviteDto.withDetails(
                invite,
                sender.getUsername(),
                sender.getDisplayName(),
                sender.getAvatarUrl(),
                invitee.getUsername(),
                invitee.getDisplayName(),
                invitee.getAvatarUrl(),
                gameName,
                lobbyName
        );
    }
}
