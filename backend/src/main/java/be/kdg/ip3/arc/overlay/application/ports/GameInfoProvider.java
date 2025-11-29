package be.kdg.ip3.arc.overlay.application.ports;

import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;

import java.util.Optional;

public interface GameInfoProvider {
    Optional<OverlayGameInfo> getGameInfo(String gameId);

    Optional<OverlayGameInfo> getGameInfoWithLobby(String gameId, String lobbyId);
}
