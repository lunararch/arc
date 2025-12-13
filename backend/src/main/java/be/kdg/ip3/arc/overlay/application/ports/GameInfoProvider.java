package be.kdg.ip3.arc.overlay.application.ports;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;

import java.util.Optional;

public interface GameInfoProvider {
    Optional<OverlayGameInfo> getGameInfo(GameId gameId);

    Optional<OverlayGameInfo> getGameInfoWithLobby(GameId gameId, LobbyId lobbyId);
}
