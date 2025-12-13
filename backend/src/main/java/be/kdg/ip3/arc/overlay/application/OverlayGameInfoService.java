package be.kdg.ip3.arc.overlay.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.overlay.application.ports.GameInfoProvider;
import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySessionRepository;
import be.kdg.ip3.arc.overlay.exceptions.OverlaySessionNotFoundException;
import be.kdg.ip3.arc.profile.shared.ProfileId;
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

    public OverlayGameInfo getGameInfo(ProfileId userId) {
        log.debug("Getting game info for user {}", userId);

        OverlaySession session = sessionRepository.findByUserId(userId)
                .filter(s -> !s.isClosed())
                .orElseThrow(() -> OverlaySessionNotFoundException.forUserId(userId));

        if (!session.isInGame()) {
            return OverlayGameInfo.empty();
        }

        GameId gameId = session.getCurrentGameId();
        LobbyId lobbyId = session.getCurrentLobbyId();

        if (lobbyId != null) {
            return gameInfoProvider.getGameInfoWithLobby(gameId, lobbyId)
                    .orElse(OverlayGameInfo.empty());
        }

        return gameInfoProvider.getGameInfo(gameId)
                .orElse(OverlayGameInfo.empty());
    }
}
