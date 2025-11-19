package be.kdg.ip3.arc.messaging.consumer;

import be.kdg.ip3.arc.lobby.application.LobbyService;
import be.kdg.ip3.arc.messaging.RabbitMQTopology;
import be.kdg.ip3.arc.messaging.events.GameEndedEvent;
import be.kdg.ip3.arc.messaging.events.GameMoveMadeEvent;
import be.kdg.ip3.arc.messaging.events.GameStartedEvent;
import be.kdg.ip3.arc.messaging.events.PlayerJoinedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameEventConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(GameEventConsumer.class);
    private final LobbyService lobbyService;

    public GameEventConsumer(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_MOVE_MADE_QUEUE)
    public void handleMoveMade(GameMoveMadeEvent event) {
        logger.info("Processing move made event: gameId={}, userId={}", 
                   event.getGameId(), event.getUserId());
        //TODO Sprint 2: Implement move tracking, spectator notifications, etc.
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_GAME_ENDED_QUEUE)
    public void handleGameEnded(GameEndedEvent event) {
        logger.info("Processing game ended event: gameId={}, result={}, winner={}, loser={}", 
                   event.getGameId(), event.getResult(), event.getWinnerId(), event.getLoserId());
        
        try {
            lobbyService.completeLobby(event.getGameId(), event.getWinnerId(), event.getLoserId());
            logger.info("Successfully completed lobby {} after game ended", event.getGameId());
        } catch (Exception e) {
            logger.error("Failed to complete lobby {} after game ended: {}", event.getGameId(), e.getMessage(), e);
        }
        
        //TODO Sprint 2: Implement achievement checking (STEAM-026), statistics update, etc.
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_GAME_STARTED_QUEUE)
    public void handleGameStarted(GameStartedEvent event) {
        logger.info("Processing game started event: gameId={}, players={}", 
                   event.getGameId(), event.getPlayerIds());
        //TODO Sprint 2: Implement lobby status update, notifications, etc.
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_PLAYER_JOINED_QUEUE)
    public void handlePlayerJoined(PlayerJoinedEvent event) {
        logger.info("Processing player joined event: gameId={}, userId={}", 
                   event.getGameId(), event.getUserId());
        //TODO Sprint 2: Implement lobby updates, notifications, etc.
    }
}
