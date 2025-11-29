package be.kdg.ip3.arc.overlay.api.dto;

import be.kdg.ip3.arc.overlay.domain.gameinfo.OverlayGameInfo;

public record OverlayGameInfoDTO(
        String gameId,
        String gameName,
        String gameIconUrl,
        String lobbyId,
        String lobbyName,
        String sessionDuration,
        int currentPlayerCount,
        int maxPlayerCount,
        boolean hasActiveGame
) {
    public static OverlayGameInfoDTO from(OverlayGameInfo gameInfo) {
        return new OverlayGameInfoDTO(
                gameInfo.getGameId(),
                gameInfo.getGameName(),
                gameInfo.getGameIconUrl(),
                gameInfo.getLobbyId(),
                gameInfo.getLobbyName(),
                gameInfo.getFormattedSessionDuration(),
                gameInfo.getCurrentPlayerCount(),
                gameInfo.getMaxPlayerCount(),
                gameInfo.hasActiveGame()
        );
    }
}
