package be.kdg.ip3.arc.overlay.events;

public class GameContextChangedEvent extends OverlayEvent {
    private final String gameId;
    private final String lobbyId;

    public GameContextChangedEvent(String sessionId, String userId, String gameId, String lobbyId) {
        super(sessionId, userId);
        this.gameId = gameId;
        this.lobbyId = lobbyId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getLobbyId() {
        return lobbyId;
    }
}
