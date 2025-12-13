package be.kdg.ip3.arc.overlay.api;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.overlay.api.dto.*;
import be.kdg.ip3.arc.overlay.application.OverlayClockService;
import be.kdg.ip3.arc.overlay.application.OverlayGameInfoService;
import be.kdg.ip3.arc.overlay.application.OverlayQueryService;
import be.kdg.ip3.arc.overlay.application.OverlaySessionService;
import be.kdg.ip3.arc.overlay.domain.clock.OverlayClock;
import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/overlay")
public class OverlayController {
    private static final Logger log = LoggerFactory.getLogger(OverlayController.class);

    private final OverlaySessionService sessionService;
    private final OverlayQueryService queryService;
    private final OverlayClockService clockService;
    private final OverlayGameInfoService gameInfoService;

    public OverlayController(OverlaySessionService sessionService,
                             OverlayQueryService queryService,
                             OverlayClockService clockService,
                             OverlayGameInfoService gameInfoService) {
        this.sessionService = sessionService;
        this.queryService = queryService;
        this.clockService = clockService;
        this.gameInfoService = gameInfoService;
    }

    @PostMapping("/session")
    public ResponseEntity<OverlaySessionDTO> getOrCreateSession(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.info("Getting or creating overlay session for user {}", userId);

        OverlaySession session = sessionService.getOrCreateSession(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(OverlaySessionDTO.from(session));
    }

    @GetMapping("/session")
    public ResponseEntity<OverlaySessionDTO> getSession(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Getting overlay session for user {}", userId);

        OverlaySession session = sessionService.getSession(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @PutMapping("/open")
    public ResponseEntity<OverlaySessionDTO> openOverlay(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.info("Opening overlay for user {}", userId);

        OverlaySession session = sessionService.openOverlay(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @PutMapping("/close")
    public ResponseEntity<OverlaySessionDTO> closeOverlay(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.info("Closing overlay for user {}", userId);

        OverlaySession session = sessionService.closeOverlay(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @DeleteMapping("/session")
    public ResponseEntity<Void> terminateSession(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.info("Terminating overlay session for user {}", userId);

        sessionService.terminateSession(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/state")
    public ResponseEntity<OverlayStateDTO> getOverlayState(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Getting complete overlay state for user {}", userId);
        OverlayQueryService.OverlayState state = queryService.getOverlayState(userId);
        return ResponseEntity.ok(OverlayStateDTO.from(state));
    }

    @GetMapping("/clock")
    public ResponseEntity<OverlayClockDTO> getClock(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String timezone) {

        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Getting clock for user {}", userId);

        OverlayClock clock;
        if (timezone != null && !timezone.isBlank()) {
            clock = clockService.getCurrentTime(timezone);
        } else {
            try {
                OverlaySession session = sessionService.getSession(userId);
                clock = clockService.getCurrentTime(session.getUserTimezone());
            } catch (Exception e) {
                clock = clockService.getCurrentTime();
            }
        }

        return ResponseEntity.ok(OverlayClockDTO.from(clock));
    }

    @PutMapping("/timezone")
    public ResponseEntity<OverlaySessionDTO> setTimezone(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SetTimezoneRequest request) {

        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.info("Setting timezone {} for user {}", request.timezone(), userId);

        OverlaySession session = sessionService.setUserTimezone(userId, request.timezone());
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @PutMapping("/game-context")
    public ResponseEntity<OverlaySessionDTO> setGameContext(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SetGameContextRequest request) {

        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        GameId gameId = GameId.of(request.gameId());
        LobbyId lobbyId = LobbyId.of(request.lobbyId());


        OverlaySession session = sessionService.setGameContext(userId, gameId, lobbyId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @DeleteMapping("/game-context")
    public ResponseEntity<OverlaySessionDTO> clearGameContext(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.info("Clearing game context for user {}", userId);

        OverlaySession session = sessionService.clearGameContext(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @GetMapping("/game-info")
    public ResponseEntity<OverlayGameInfoDTO> getGameInfo(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Getting game info for user {}", userId);

        OverlayGameInfo gameInfo = gameInfoService.getGameInfo(userId);
        return ResponseEntity.ok(OverlayGameInfoDTO.from(gameInfo));
    }

    @PutMapping("/windows/chat/toggle")
    public ResponseEntity<OverlaySessionDTO> toggleChatWindow(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Toggling chat window for user {}", userId);

        OverlaySession session = sessionService.toggleChatWindow(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @PutMapping("/windows/friends/toggle")
    public ResponseEntity<OverlaySessionDTO> toggleFriendsWindow(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Toggling friends window for user {}", userId);

        OverlaySession session = sessionService.toggleFriendsWindow(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @PutMapping("/windows/game-info/toggle")
    public ResponseEntity<OverlaySessionDTO> toggleGameInfoWindow(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        log.debug("Toggling game info window for user {}", userId);

        OverlaySession session = sessionService.toggleGameInfoWindow(userId);
        return ResponseEntity.ok(OverlaySessionDTO.from(session));
    }

    @PostMapping("/activity")
    public ResponseEntity<Void> recordActivity(@AuthenticationPrincipal Jwt jwt) {
        ProfileId userId = ProfileId.of(jwt.getClaimAsString("sub"));
        sessionService.recordActivity(userId);
        return ResponseEntity.ok().build();
    }
}
