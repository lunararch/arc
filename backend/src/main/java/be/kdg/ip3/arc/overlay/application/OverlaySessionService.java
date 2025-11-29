package be.kdg.ip3.arc.overlay.application;

import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySessionRepository;
import be.kdg.ip3.arc.overlay.exceptions.OverlaySessionNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.ZoneId;

@Service
@Transactional
public class OverlaySessionService {
    private static final Logger log = LoggerFactory.getLogger(OverlaySessionService.class);

    private final OverlaySessionRepository sessionRepository;

    public OverlaySessionService(OverlaySessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public OverlaySession getOrCreateSession(String userId) {
        log.info("Getting or creating overlay session for user {}", userId);

        return sessionRepository.findByUserId(userId)
                .filter(session -> !session.isClosed())
                .orElseGet(() -> {
                    OverlaySession newSession = new OverlaySession(userId);
                    return sessionRepository.save(newSession);
                });
    }

    public OverlaySession openOverlay(String userId) {
        log.info("Opening overlay for user {}", userId);

        OverlaySession session = getOrCreateSession(userId);
        session.open();
        return sessionRepository.save(session);
    }

    public OverlaySession closeOverlay(String userId) {
        log.info("Closing overlay for user {}", userId);

        OverlaySession session = findSessionByUserId(userId);
        session.close();
        return sessionRepository.save(session);
    }

    public void terminateSession(String userId) {
        log.info("Terminating overlay session for user {}", userId);

        sessionRepository.findByUserId(userId).ifPresent(session -> {
            session.terminate();
            sessionRepository.delete(session);
        });
    }

    public OverlaySession setGameContext(String userId, String gameId, String lobbyId) {
        log.info("Setting game context for user {}: gameId={}, lobbyId={}", userId, gameId, lobbyId);

        OverlaySession session = getOrCreateSession(userId);
        session.putGameContext(gameId, lobbyId);
        return sessionRepository.save(session);
    }

    public OverlaySession clearGameContext(String userId) {
        log.info("Clearing game context for user {}", userId);

        OverlaySession session = findSessionByUserId(userId);
        session.clearGameContext();
        return sessionRepository.save(session);
    }

    public OverlaySession toggleChatWindow(String userId) {
        log.debug("Toggling chat window for user {}", userId);

        OverlaySession session = findSessionByUserId(userId);
        session.toggleChatWindow();
        return sessionRepository.save(session);
    }

    public OverlaySession toggleFriendsWindow(String userId) {
        log.debug("Toggling friends window for user {}", userId);

        OverlaySession session = findSessionByUserId(userId);
        session.toggleFriendsWindow();
        return sessionRepository.save(session);
    }

    public OverlaySession toggleGameInfoWindow(String userId) {
        log.debug("Toggling game info window for user {}", userId);

        OverlaySession session = findSessionByUserId(userId);
        session.toggleGameInfoWindow();
        return sessionRepository.save(session);
    }

    public OverlaySession setUserTimezone(String userId, String timezone) {
        log.info("Setting timezone {} for user {}", timezone, userId);

        OverlaySession session = findSessionByUserId(userId);
        session.putUserTimezone(ZoneId.of(timezone));
        return sessionRepository.save(session);
    }

    public OverlaySession getSession(String userId) {
        return findSessionByUserId(userId);
    }

    public OverlaySession getSessionById(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> OverlaySessionNotFoundException.forSessionId(sessionId));
    }

    public void recordActivity(String userId) {
        sessionRepository.findByUserId(userId).ifPresent(session -> {
            session.recordActivity();
            sessionRepository.save(session);
        });
    }

    private OverlaySession findSessionByUserId(String userId) {
        return sessionRepository.findByUserId(userId)
                .filter(session -> !session.isClosed())
                .orElseThrow(() -> OverlaySessionNotFoundException.forUserId(userId));
    }
}
