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
    public ResponseEntity<LobbyInviteDto> sendInvite(
            @PathVariable String lobbyId,
            @Valid @RequestBody SendInviteRequest request) {
        LobbyInvite invite = inviteService.sendInvite(
                LobbyId.of(lobbyId),
                ProfileId.of(request.inviteeId())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(invite));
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
    public ResponseEntity<LobbyDTO> acceptInvite(@PathVariable String inviteId) {
        Lobby lobby = inviteService.acceptInvite(LobbyInviteId.of(inviteId));
        return ResponseEntity.ok(LobbyDTO.from(lobby));
    }

    @PostMapping("/invites/{inviteId}/decline")
    public ResponseEntity<Map<String, String>> declineInvite(@PathVariable String inviteId) {
        inviteService.declineInvite(LobbyInviteId.of(inviteId));
        return ResponseEntity.ok(Map.of("message", "Invite declined"));
    }

    @DeleteMapping("/invites/{inviteId}")
    public ResponseEntity<Map<String, String>> cancelInvite(@PathVariable String inviteId) {
        inviteService.cancelInvite(LobbyInviteId.of(inviteId));
        return ResponseEntity.ok(Map.of("message", "Invite cancelled"));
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
