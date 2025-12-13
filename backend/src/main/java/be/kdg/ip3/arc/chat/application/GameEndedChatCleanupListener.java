package be.kdg.ip3.arc.chat.application;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.messaging.events.internal.PlatformGameEndedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
public class GameEndedChatCleanupListener {
    private static final Logger log = LoggerFactory.getLogger(GameEndedChatCleanupListener.class);

    private final ChatFacade chatFacade;

    public GameEndedChatCleanupListener(ChatFacade chatFacade) {
        this.chatFacade = chatFacade;
    }

    @EventListener
    public void onPlatformGameEnded(PlatformGameEndedEvent event) {
        LobbyId lobbyId = event.getLobbyId();
        cleanupChatRoom(lobbyId, event.getExternalGameId());
    }

    private void cleanupChatRoom(LobbyId lobbyId, GameId externalGameId) {
        try {
            chatFacade.cleanupEmptyGameChatRoom(lobbyId);
            log.debug("Cleaned up empty chat room for gameSession {} (external: {})",
                    lobbyId, externalGameId);
        } catch (Exception e) {
            log.warn("Failed to cleanup chat room for gameSession {}: {}",
                    lobbyId, e.getMessage());
        }
    }
}