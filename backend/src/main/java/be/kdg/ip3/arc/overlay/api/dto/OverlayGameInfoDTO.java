package be.kdg.ip3.arc.overlay.api.dto;

import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;

public record OverlayGameInfoDTO(
        String gameId,
        String gameName,
        String gameIconUrl,
        String lobbyId,
        String lobbyName,
        int currentPlayerCount,
        int maxPlayerCount,
        boolean hasActiveGame
) {
    public static OverlayGameInfoDTO from(OverlayGameInfo gameInfo) {
        return new OverlayGameInfoDTO(
                gameInfo.gameId().id(),
                gameInfo.gameName(),
                gameInfo.gameIconUrl(),
                gameInfo.lobbyId().id(),
                gameInfo.lobbyName(),
                gameInfo.currentPlayerCount(),
                gameInfo.maxPlayerCount(),
                gameInfo.hasActiveGame()
        );
    }
}
