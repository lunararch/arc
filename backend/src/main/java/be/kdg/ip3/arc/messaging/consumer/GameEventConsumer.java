package be.kdg.ip3.arc.messaging.consumer;

import be.kdg.ip3.arc.lobby.application.GameLobbyOrchestrator;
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

    private static final Logger log = LoggerFactory.getLogger(GameEventConsumer.class);
    private final GameLobbyOrchestrator orchestrator;

    public GameEventConsumer(GameLobbyOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_MOVE_MADE_QUEUE)
    public void handleMoveMade(GameMoveMadeEvent event) {
        log.debug("move_made received for gameId={}", event.getGameId());
        // Future: delegate to a spectator/move tracker service
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_GAME_ENDED_QUEUE)
    public void handleGameEnded(GameEndedEvent event) {
        log.debug("game_ended received for gameId={}", event.getGameId());
        try {
            orchestrator.processGameEnded(event);
        } catch (Exception ex) {
            log.error("Failed processing game ended for {}: {}", event.getGameId(), ex.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_GAME_STARTED_QUEUE)
    public void handleGameStarted(GameStartedEvent event) {
        log.debug("game_started received for gameId={}", event.getGameId());
        try {
            orchestrator.processGameStarted(event);
        } catch (Exception ex) {
            log.error("Failed processing game started for {}: {}", event.getGameId(), ex.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_PLAYER_JOINED_QUEUE)
    public void handlePlayerJoined(PlayerJoinedEvent event) {
        log.debug("player_joined received for gameId={}, userId={}", event.getGameId(), event.getUserId());
    }
}
