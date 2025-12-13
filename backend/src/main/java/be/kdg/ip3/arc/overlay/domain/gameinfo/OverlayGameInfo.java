package be.kdg.ip3.arc.overlay.domain.gameinfo;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record OverlayGameInfo(GameId gameId, String gameName, String gameIconUrl, LobbyId lobbyId, String lobbyName,
                              int currentPlayerCount, int maxPlayerCount) {

    public static OverlayGameInfo empty() {
        return new OverlayGameInfo(null, null, null, null, null, 0, 0);
    }

    public boolean hasActiveGame() {
        return gameId != null;
    }
}
