package be.kdg.ip3.arc.overlay.application;

import be.kdg.ip3.arc.overlay.domain.clock.OverlayClock;
import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySessionRepository;
import be.kdg.ip3.arc.overlay.exceptions.OverlaySessionNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(readOnly = true)
public class OverlayQueryService {
    private static final Logger log = LoggerFactory.getLogger(OverlayQueryService.class);

    private final OverlaySessionRepository sessionRepository;
    private final OverlayClockService clockService;
    private final OverlayGameInfoService gameInfoService;

    public OverlayQueryService(OverlaySessionRepository sessionRepository,
                               OverlayClockService clockService,
                               OverlayGameInfoService gameInfoService) {
        this.sessionRepository = sessionRepository;
        this.clockService = clockService;
        this.gameInfoService = gameInfoService;
    }

    public OverlayState getOverlayState(String userId) {
        log.debug("Getting overlay state for user {}", userId);
        
        OverlaySession session = sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .orElseThrow(() -> OverlaySessionNotFoundException.forUserId(userId));

        OverlayClock clock = clockService.getCurrentTime(session.getUserTimezone());
        OverlayGameInfo gameInfo = gameInfoService.getGameInfo(userId);

        return new OverlayState(session, clock, gameInfo);
    }

    public OverlaySession getSession(String userId) {
        return sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .orElseThrow(() -> OverlaySessionNotFoundException.forUserId(userId));
    }

    public boolean hasActiveSession(String userId) {
        return sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .isPresent();
    }

    public boolean isOverlayVisible(String userId) {
        return sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .map(OverlaySession::isActive)
                .orElse(false);
    }

    public record OverlayState(
            OverlaySession session,
            OverlayClock clock,
            OverlayGameInfo gameInfo
    ) {}
}
