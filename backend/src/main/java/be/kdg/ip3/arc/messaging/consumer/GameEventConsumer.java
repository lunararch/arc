package be.kdg.ip3.arc.messaging.consumer;

import be.kdg.ip3.arc.achievement.application.AchievementService;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.application.GameLobbyOrchestrator;
import be.kdg.ip3.arc.messaging.RabbitMQTopology;
import be.kdg.ip3.arc.messaging.events.*;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class GameEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(GameEventConsumer.class);
    private final GameLobbyOrchestrator orchestrator;
    private final GameEventTranslator eventTranslator;
    private final AchievementService achievementService;
    private final ProfileService profileService;
    private final ApplicationEventPublisher eventPublisher;

    public GameEventConsumer(GameLobbyOrchestrator orchestrator, GameEventTranslator eventTranslator,
                             AchievementService achievementService, ProfileService profileService,
                             ApplicationEventPublisher eventPublisher) {
        this.orchestrator = orchestrator;
        this.eventTranslator = eventTranslator;
        this.achievementService = achievementService;
        this.profileService = profileService;
        this.eventPublisher = eventPublisher;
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
//            // Update lobby status to COMPLETED
            orchestrator.processGameEnded(event);
//            // Translate and publish for notifications
            eventTranslator.translateAndPublish(event);
        } catch (Exception ex) {
            log.error("Failed processing game ended for {}: {}", event.getGameId(), ex.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_GAME_STARTED_QUEUE)
    public void handleGameStarted(GameStartedEvent event) {
        log.debug("game_started received for gameId={}", event.getGameId());
        try {
            orchestrator.processGameStarted(event);
            eventPublisher.publishEvent(event);
        } catch (Exception ex) {
            log.error("Failed processing game started for {}: {}", event.getGameId(), ex.getMessage());
        }
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_PLAYER_JOINED_QUEUE)
    public void handlePlayerJoined(PlayerJoinedEvent event) {
        log.debug("player_joined received for gameId={}, userId={}", event.getGameId(), event.getUserId());
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_ACHIEVEMENT_QUEUE)
    public void handleAchievementAcquired(AchievementAcquiredEvent event) {
        if (event.getPlayerId() != null && event.getPlayerId().toUpperCase().startsWith("AI")) {
            log.debug("Skipping achievement for AI player={}", event.getPlayerId());
            return;
        }
        
        log.info("achievement_acquired received for player={}, achievement={}, game={}",
                event.getPlayerId(), event.getAchievementId(), event.getGameId());
        try {
            Profile profile = profileService.getProfileById(ProfileId.of(event.getPlayerId()));
            
            achievementService.unlockAchievement(
                    profile.getId(),
                    GameId.of(event.getGameId()),
                    event.getAchievementId(),
                    null
            );
        } catch (Exception ex) {
            log.error("Failed processing achievement for player {}: {}",
                    event.getPlayerId(), ex.getMessage(), ex);
        }
    }
}
