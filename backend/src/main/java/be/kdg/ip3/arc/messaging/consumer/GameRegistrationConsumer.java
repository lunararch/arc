package be.kdg.ip3.arc.messaging.consumer;

import be.kdg.ip3.arc.gamecatalog.application.GameCatalogService;
import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameAlreadyExistsException;
import be.kdg.ip3.arc.messaging.RabbitMQTopology;
import be.kdg.ip3.arc.messaging.events.GameRegisteredEvent;
import be.kdg.ip3.arc.messaging.events.GameRegistrationConfirmedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class GameRegistrationConsumer {

    private static final Logger log = LoggerFactory.getLogger(GameRegistrationConsumer.class);

    private final GameCatalogService gameCatalogService;
    private final RabbitTemplate rabbitTemplate;

    public GameRegistrationConsumer(GameCatalogService gameCatalogService, RabbitTemplate rabbitTemplate) {
        this.gameCatalogService = gameCatalogService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQTopology.PLATFORM_GAME_REGISTRATION_QUEUE)
    public void handleGameRegistration(GameRegisteredEvent event) {
        log.info("📨 Received game registration request: gameName={}, registrationId={}, frontendUrl={}",
                event.getGameName(), event.getRegistrationId(), event.getFrontendUrl());

        try {
            List<AchievementDefinition> achievementDefinitions = event.getAvailableAchievements() != null
                    ? event.getAvailableAchievements().stream()
                            .map(info -> new AchievementDefinition(info.getCode(), info.getName(), info.getDescription()))
                            .collect(Collectors.toList())
                    : Collections.emptyList();

            Game game = gameCatalogService.registerGame(
                    event.getGameName(),
                    event.getDescription(),
                    event.getVersion(),
                    event.getPictureUrl(),
                    event.getFrontendUrl(),
                    achievementDefinitions,
                    null,
                    null,
                    event.getRules()
            );

            log.info("✅ Game '{}' registered successfully with ID: {}, {} achievements, rules: {}",
                    game.getName(), game.getGameId(), achievementDefinitions.size(),
                    event.getRules() != null ? "yes" : "no");

            sendConfirmation(event, game, "Game registered successfully");

        } catch (GameAlreadyExistsException e) {
            log.warn("⚠️ Game '{}' already exists, updating rules and sending confirmation with existing game ID", event.getGameName());

            if (event.getRules() != null) {
                gameCatalogService.updateGameRules(event.getGameName(), event.getRules());
            }
            
            gameCatalogService.findGameIdByNameIgnoreCase(event.getGameName())
                    .ifPresent(gameId -> {
                        sendConfirmationWithExistingGame(event, gameId, "Game already registered");
                    });
        } catch (Exception e) {
            log.error("❌ Failed to register game '{}': {}", event.getGameName(), e.getMessage(), e);
        }
    }

    private void sendConfirmation(GameRegisteredEvent event, Game game, String message) {
        String routingKey = determineConfirmationRoutingKey(event.getGameName());
        
        GameRegistrationConfirmedEvent confirmation = new GameRegistrationConfirmedEvent(
                event.getRegistrationId(),
                game.getGameId().toString(),
                game.getName(),
                message
        );

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.GAME_EVENTS_EXCHANGE,
                routingKey,
                confirmation
        );

        log.info("📤 Sent registration confirmation to {}: gameId={}", routingKey, game.getGameId());
    }

    private void sendConfirmationWithExistingGame(GameRegisteredEvent event, String gameId, String message) {
        String routingKey = determineConfirmationRoutingKey(event.getGameName());
        
        GameRegistrationConfirmedEvent confirmation = new GameRegistrationConfirmedEvent(
                event.getRegistrationId(),
                gameId,
                event.getGameName(),
                message
        );

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.GAME_EVENTS_EXCHANGE,
                routingKey,
                confirmation
        );

        log.info("📤 Sent registration confirmation (existing game) to {}: gameId={}", routingKey, gameId);
    }

    private String determineConfirmationRoutingKey(String gameName) {
        if (gameName == null) {
            return "game.unknown.registration_confirmed";
        }
        
        String normalizedName = gameName.toLowerCase().trim();
        
        return switch (normalizedName) {
            case "blokus" -> RabbitMQTopology.ROUTING_KEY_BLOKUS_REGISTRATION_CONFIRMED;
            case "go" -> RabbitMQTopology.ROUTING_KEY_GO_REGISTRATION_CONFIRMED;
            default -> "game." + normalizedName.replaceAll("\\s+", "_") + ".registration_confirmed";
        };
    }
}
