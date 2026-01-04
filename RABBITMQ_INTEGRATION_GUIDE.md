# ARC Platform - RabbitMQ Integration Guide for External Games

**Version 1.0** | **Last Updated: January 2026**

This document describes how external games should integrate with the ARC platform using RabbitMQ messaging (the **Published Language** pattern in DDD terms).

---

## Table of Contents

1. [Overview](#1-overview)
2. [Connection Configuration](#2-connection-configuration)
3. [Exchange & Routing Keys](#3-exchange--routing-keys)
4. [Message Schemas](#4-message-schemas)
5. [Integration Flow](#5-integration-flow)
6. [Code Examples](#6-code-examples)
7. [Best Practices](#7-best-practices)

---

## 1. Overview

The ARC platform uses RabbitMQ as its messaging infrastructure. External games communicate with the platform by:

1. **Publishing events** to the `game.events.topic` exchange
2. **Listening for responses** on game-specific queues

### Architecture

```
┌─────────────────┐                    ┌─────────────────────┐
│  External Game  │                    │    ARC Platform     │
│    Backend      │                    │      Backend        │
└────────┬────────┘                    └──────────┬──────────┘
         │                                        │
         │  GameStartedEvent                      │
         │  GameMoveMadeEvent         ◄───────────┤ GameRegistrationConfirmed
         │  GameEndedEvent                        │
         │  AchievementAcquiredEvent              │
         │  GameRegisteredMessage                 │
         │                                        │
         ▼                                        ▼
┌────────────────────────────────────────────────────────────┐
│                    RabbitMQ Broker                         │
│  ┌──────────────────────────────────────────────────────┐  │
│  │           game.events.topic (Exchange)               │  │
│  └──────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────┘
```

---

## 2. Connection Configuration

### Environment Variables

```yaml
spring:
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USERNAME:guest}
    password: ${RABBITMQ_PASSWORD:guest}
```

### Production Values

| Environment | Host | Port | Virtual Host |
|-------------|------|------|--------------|
| Local Dev | localhost | 5672 | / |
| Docker | rabbitmq | 5672 | / |
| Production | Contact ARC team | 5672 | /arc |

---

## 3. Exchange & Routing Keys

### Main Exchange

| Exchange Name | Type | Description |
|--------------|------|-------------|
| `game.events.topic` | Topic | All game events flow through this exchange |

### Routing Key Patterns

The routing key pattern is: `game.{gameType}.{eventType}`

| Event Type | Routing Key Pattern | Example |
|------------|---------------------|---------|
| Game Started | `game.{gameType}.game_started` | `game.chess.game_started` |
| Move Made | `game.{gameType}.move_made` | `game.chess.move_made` |
| Game Ended | `game.{gameType}.game_ended` | `game.chess.game_ended` |
| Achievement | `game.{gameType}.achievement_acquired` | `game.chess.achievement_acquired` |
| Registration | `game.registered` | `game.registered` |
| Registration Confirmed | `game.{gameType}.registration_confirmed` | `game.chess.registration_confirmed` |

### Platform Queues (for reference)

These are the queues the ARC platform listens on:

| Queue Name | Bound Routing Keys |
|------------|-------------------|
| `platform.game_started.queue` | `game.*.game_started` |
| `platform.move_made.queue` | `game.*.move_made` |
| `platform.game_ended.queue` | `game.*.game_ended` |
| `platform.achievements.queue` | `game.*.achievement_acquired` |
| `platform.game_registration.queue` | `game.registered` |

---

## 4. Message Schemas

### 4.1 GameRegisteredMessage

Publish this message to auto-register your game with the platform.

**Routing Key:** `game.registered`

```json
{
  "eventType": "GAME_REGISTERED",
  "timestamp": "2026-01-04T15:30:00",
  "registrationId": "550e8400-e29b-41d4-a716-446655440000",
  "gameName": "My Board Game",
  "description": "A fun multiplayer board game",
  "version": "1.0.0",
  "frontendUrl": "http://localhost:3000",
  "pictureUrl": "https://example.com/icon.png",
  "rules": "# Game Rules\n\nMarkdown content here...",
  "availableAchievements": [
    {
      "code": "FIRST_WIN",
      "name": "First Victory",
      "description": "Win your first game"
    },
    {
      "code": "WINNING_STREAK",
      "name": "Winning Streak",
      "description": "Win 5 games in a row"
    }
  ]
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| eventType | string | Yes | Must be `"GAME_REGISTERED"` |
| timestamp | ISO 8601 | Yes | When the message was created |
| registrationId | UUID | Yes | Unique ID for this registration (generate UUID) |
| gameName | string | Yes | Display name in catalog |
| description | string | Yes | Game description |
| version | string | Yes | Current game version |
| frontendUrl | URL | Yes | Where your game frontend is hosted |
| pictureUrl | URL | No | Game icon/logo |
| rules | string | No | Markdown-formatted rules |
| availableAchievements | array | No | Achievements your game supports |

---

### 4.2 GameRegistrationConfirmedEvent

Listen for this message to confirm your registration and get your assigned gameId.

**Queue:** Listen on `game.{your-game-name}.registration_confirmed`

```json
{
  "eventType": "GAME_REGISTRATION_CONFIRMED",
  "timestamp": "2026-01-04T15:30:05",
  "registrationId": "550e8400-e29b-41d4-a716-446655440000",
  "gameId": "123e4567-e89b-12d3-a456-426614174000",
  "gameName": "My Board Game",
  "message": "Game registered successfully"
}
```

**Important:** Store the `gameId` - you'll need it for all future API calls and events.

---

### 4.3 GameStartedEvent

Publish when a new game session begins (after lobby starts).

**Routing Key:** `game.{your-game-type}.game_started`

```json
{
  "gameId": "123e4567-e89b-12d3-a456-426614174000",
  "gameType": "myboardgame",
  "playerIds": [
    "user1-uuid-here",
    "user2-uuid-here"
  ],
  "timestamp": "2026-01-04T16:00:00"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| gameId | string | Yes | Your registered game ID |
| gameType | string | Yes | Your game type identifier (lowercase, no spaces) |
| playerIds | array | Yes | UUIDs of players in this session |
| timestamp | ISO 8601 | Yes | When the game started |

---

### 4.4 GameMoveMadeEvent

Publish when a player makes a move (optional but useful for analytics).

**Routing Key:** `game.{your-game-type}.move_made`

```json
{
  "gameId": "game-session-123",
  "gameType": "myboardgame",
  "userId": "user1-uuid-here",
  "move": {
    "type": "PLACE_PIECE",
    "position": {"x": 3, "y": 5},
    "piece": "KNIGHT"
  },
  "timestamp": "2026-01-04T16:05:30"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| gameId | string | Yes | Game session identifier |
| gameType | string | Yes | Your game type |
| userId | UUID | Yes | Player who made the move |
| move | object | Yes | Game-specific move data (any structure) |
| timestamp | ISO 8601 | Yes | When the move was made |

The `move` field is flexible - use whatever structure makes sense for your game.

---

### 4.5 GameEndedEvent

Publish when a game session ends. This updates player statistics.

**Routing Key:** `game.{your-game-type}.game_ended`

```json
{
  "gameId": "game-session-123",
  "gameType": "myboardgame",
  "winnerId": "user1-uuid-here",
  "loserId": "user2-uuid-here",
  "result": "WIN",
  "timestamp": "2026-01-04T16:45:00"
}
```

For multiplayer games with multiple losers:

```json
{
  "gameId": "game-session-123",
  "gameType": "myboardgame",
  "winnerId": "user1-uuid-here",
  "loserId": ["user2-uuid", "user3-uuid", "user4-uuid"],
  "result": "WIN",
  "timestamp": "2026-01-04T16:45:00"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| gameId | string | Yes | Game session identifier |
| gameType | string | Yes | Your game type |
| winnerId | UUID | No | Winner's ID (null for draw) |
| loserId | UUID or array | No | Single loser or array of losers |
| result | string | Yes | `WIN`, `DRAW`, `FORFEIT`, or `TIMEOUT` |
| timestamp | ISO 8601 | Yes | When the game ended |

---

### 4.6 AchievementAcquiredEvent

Publish when a player earns an achievement.

**Routing Key:** `game.{your-game-type}.achievement_acquired`

```json
{
  "eventType": "ACHIEVEMENT_ACQUIRED",
  "playerId": "user1-uuid-here",
  "achievementId": "FIRST_WIN",
  "gameId": "123e4567-e89b-12d3-a456-426614174000",
  "gameInstanceId": "game-session-123",
  "timestamp": "2026-01-04T16:45:00"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| eventType | string | Yes | Must be `"ACHIEVEMENT_ACQUIRED"` |
| playerId | UUID | Yes | Player who earned the achievement |
| achievementId | string | Yes | Achievement code (from registration) |
| gameId | UUID | Yes | Your registered game ID |
| gameInstanceId | string | No | Specific game session ID |
| timestamp | ISO 8601 | Yes | When the achievement was earned |

**Note:** The `achievementId` must match one of the codes you defined in your `availableAchievements` during registration.

---

## 5. Integration Flow

### 5.1 Registration Flow

```
┌──────────────┐     ┌────────────┐     ┌──────────────┐
│ Your Game    │     │  RabbitMQ  │     │ ARC Platform │
│   Backend    │     │            │     │              │
└──────┬───────┘     └──────┬─────┘     └──────┬───────┘
       │                    │                  │
       │ GameRegisteredMsg  │                  │
       ├───────────────────►│                  │
       │                    │ consume          │
       │                    ├─────────────────►│
       │                    │                  │ register game
       │                    │                  │
       │                    │ ConfirmedEvent   │
       │◄───────────────────┼──────────────────┤
       │                    │                  │
       │ Store gameId       │                  │
       │                    │                  │
```

### 5.2 Game Session Flow

```
┌──────────────┐     ┌────────────┐     ┌──────────────┐
│ Your Game    │     │  RabbitMQ  │     │ ARC Platform │
│   Backend    │     │            │     │              │
└──────┬───────┘     └──────┬─────┘     └──────┬───────┘
       │                    │                  │
       │ GameStartedEvent   │                  │
       ├───────────────────►│                  │
       │                    │─────────────────►│ update lobby
       │                    │                  │
       │ GameMoveMadeEvent  │                  │
       ├───────────────────►│                  │
       │                    │─────────────────►│ analytics
       │                    │                  │
       │ AchievementEvent   │                  │
       ├───────────────────►│                  │
       │                    │─────────────────►│ unlock achievement
       │                    │                  │
       │ GameEndedEvent     │                  │
       ├───────────────────►│                  │
       │                    │─────────────────►│ complete lobby
       │                    │                  │ update stats
```

---

## 6. Code Examples

### 6.1 Spring Boot Configuration

```java
@Configuration
public class RabbitMQConfig {
    
    public static final String GAME_EVENTS_EXCHANGE = "game.events.topic";
    
    // Routing keys for YOUR game (replace 'mygame' with your game type)
    public static final String ROUTING_KEY_GAME_STARTED = "game.mygame.game_started";
    public static final String ROUTING_KEY_MOVE_MADE = "game.mygame.move_made";
    public static final String ROUTING_KEY_GAME_ENDED = "game.mygame.game_ended";
    public static final String ROUTING_KEY_ACHIEVEMENT = "game.mygame.achievement_acquired";
    public static final String ROUTING_KEY_REGISTERED = "game.registered";
    
    @Bean
    public TopicExchange gameEventsExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE, true, false);
    }
    
    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }
}
```

### 6.2 Event Publisher Service

```java
@Service
public class GameEventPublisher {
    
    private final RabbitTemplate rabbitTemplate;
    
    public GameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    public void publishGameStarted(String gameId, List<String> playerIds) {
        GameStartedEvent event = new GameStartedEvent(gameId, "mygame", playerIds);
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.GAME_EVENTS_EXCHANGE,
            RabbitMQConfig.ROUTING_KEY_GAME_STARTED,
            event
        );
    }
    
    public void publishGameEnded(String gameId, String winnerId, String loserId, String result) {
        GameEndedEvent event = new GameEndedEvent(gameId, "mygame", winnerId, loserId, result);
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.GAME_EVENTS_EXCHANGE,
            RabbitMQConfig.ROUTING_KEY_GAME_ENDED,
            event
        );
    }
    
    public void publishAchievementAcquired(String playerId, String achievementCode, String gameId) {
        AchievementAcquiredEvent event = new AchievementAcquiredEvent(
            playerId, achievementCode, gameId, null, "ACHIEVEMENT_ACQUIRED", LocalDateTime.now()
        );
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.GAME_EVENTS_EXCHANGE,
            RabbitMQConfig.ROUTING_KEY_ACHIEVEMENT,
            event
        );
    }
}
```

### 6.3 Registration Service

```java
@Service
public class GameRegistrationService {
    
    private final RabbitTemplate rabbitTemplate;
    private String gameId; // Store after confirmation
    
    @Value("${game.name}")
    private String gameName;
    
    @Value("${game.frontend.url}")
    private String frontendUrl;
    
    @PostConstruct
    public void init() {
        attemptRegistration();
    }
    
    private void attemptRegistration() {
        String registrationId = UUID.randomUUID().toString();
        
        GameRegisteredMessage message = new GameRegisteredMessage(
            "GAME_REGISTERED",
            LocalDateTime.now(),
            registrationId,
            frontendUrl,
            null, // pictureUrl
            gameName,
            "My awesome game description",
            "1.0.0",
            List.of(
                new AchievementInfo("FIRST_WIN", "First Victory", "Win your first game")
            ),
            "# Game Rules\n\nYour rules here..."
        );
        
        rabbitTemplate.convertAndSend(
            "game.events.topic",
            "game.registered",
            message
        );
    }
}
```

### 6.4 Registration Confirmation Listener

```java
@Component
public class RegistrationResponseListener {
    
    private final GameRegistrationService registrationService;
    
    // Replace 'mygame' with your game name
    @RabbitListener(queues = "game.mygame.registration_confirmed")
    public void handleRegistrationConfirmed(GameRegistrationConfirmedEvent event) {
        log.info("✅ Game registered! GameId: {}", event.getGameId());
        registrationService.confirmRegistration(event.getGameId());
    }
}
```

---

## 7. Best Practices

### Message Publishing

1. **Always include timestamps** - Use ISO 8601 format
2. **Use consistent game type** - Same value across all events
3. **Generate unique IDs** - For registration and game sessions
4. **Handle failures gracefully** - Implement retry logic

### Achievement Tracking

1. **Check locally first** - Avoid publishing duplicate achievements
2. **Use exact codes** - Achievement IDs must match registration
3. **Include game context** - Always include gameId and gameInstanceId

### Error Handling

```java
public void publishEvent(Object event, String routingKey) {
    try {
        rabbitTemplate.convertAndSend(
            GAME_EVENTS_EXCHANGE,
            routingKey,
            event
        );
    } catch (AmqpException e) {
        log.error("Failed to publish event: {}", e.getMessage());
        // Implement retry or dead letter handling
    }
}
```

### Connection Resilience

```yaml
spring:
  rabbitmq:
    connection-timeout: 10000
    template:
      retry:
        enabled: true
        initial-interval: 1000
        max-attempts: 3
        max-interval: 10000
```

---

## Quick Reference

| Action | Method | Destination |
|--------|--------|-------------|
| Register game | Publish | `game.registered` |
| Receive confirmation | Listen | `game.{type}.registration_confirmed` |
| Game started | Publish | `game.{type}.game_started` |
| Move made | Publish | `game.{type}.move_made` |
| Game ended | Publish | `game.{type}.game_ended` |
| Achievement earned | Publish | `game.{type}.achievement_acquired` |
| Send heartbeat | REST POST | `/api/games/{gameId}/heartbeat` |

---

For more information, see:
- [Game Integration Guide](./GAME_INTEGRATION_GUIDE.md)
- [OpenAPI Specification](./external-game-integration-api.yaml)
- [Swagger UI](http://localhost:8081/swagger-ui.html)
