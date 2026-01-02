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
        
        if (lobbyId == null) {
            log.debug("Skipping chat cleanup for game ended event with null lobbyId");
            return;
        }
        
        cleanupChatRoom(lobbyId);
    }

    private void cleanupChatRoom(LobbyId lobbyId) {
        try {
            chatFacade.cleanupEmptyGameChatRoom(lobbyId);
            log.debug("Cleaned up empty chat room for gameSession {}", lobbyId);
        } catch (Exception e) {
            log.warn("Failed to cleanup chat room for gameSession {}: {}",
                    lobbyId, e.getMessage());
        }
    }
}