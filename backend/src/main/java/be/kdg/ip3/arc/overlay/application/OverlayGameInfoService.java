package be.kdg.ip3.arc.overlay.application;

import be.kdg.ip3.arc.overlay.application.ports.GameInfoProvider;
import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySessionRepository;
import be.kdg.ip3.arc.overlay.exceptions.OverlaySessionNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OverlayGameInfoService {
    private static final Logger log = LoggerFactory.getLogger(OverlayGameInfoService.class);

    private final OverlaySessionRepository sessionRepository;
    private final GameInfoProvider gameInfoProvider;

    public OverlayGameInfoService(OverlaySessionRepository sessionRepository,
                                   GameInfoProvider gameInfoProvider) {
        this.sessionRepository = sessionRepository;
        this.gameInfoProvider = gameInfoProvider;
    }

    public OverlayGameInfo getGameInfo(String userId) {
        log.debug("Getting game info for user {}", userId);
        
        OverlaySession session = sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .orElseThrow(() -> OverlaySessionNotFoundException.forUserId(userId));

        if (!session.isInGame()) {
            return OverlayGameInfo.empty();
        }

        String gameId = session.getCurrentGameId();
        String lobbyId = session.getCurrentLobbyId();

        if (lobbyId != null) {
            return gameInfoProvider.getGameInfoWithLobby(gameId, lobbyId)
                    .orElse(OverlayGameInfo.empty());
        }

        return gameInfoProvider.getGameInfo(gameId)
                .orElse(OverlayGameInfo.empty());
    }

    public boolean isInGame(String userId) {
        return sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .map(OverlaySession::isInGame)
                .orElse(false);
    }
}
