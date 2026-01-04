# ARC Platform - External Game Developer Quick Start

**Version 1.0** | **Last Updated: January 2026**

Welcome to the ARC Platform! This quick start guide will help you integrate your game into our multi-game platform in minutes.

---

## Prerequisites

- Your game backend with RabbitMQ support
- Spring Boot (recommended) or any framework with AMQP support
- Docker (for local development)

---

## Quick Integration Checklist

- [ ] Register your game (REST or RabbitMQ)
- [ ] Implement heartbeat (every 30 seconds)
- [ ] Connect to RabbitMQ and publish events
- [ ] Define achievements in `achievements.json`
- [ ] (Optional) Add game rules in `rules.md`

---

## Step 1: Register Your Game

### Option A: REST API Registration

```bash
POST http://localhost:8081/api/games/register
Content-Type: application/json

{
  "name": "My Board Game",
  "description": "A fun multiplayer board game",
  "version": "1.0.0",
  "gameUrl": "http://localhost:3000",
  "iconUrl": "https://example.com/icon.png",
  "achievements": [
    {
      "code": "FIRST_WIN",
      "name": "First Victory",
      "description": "Win your first game",
      "creditReward": 100
    }
  ],
  "rules": "# Game Rules\n\nYour rules in Markdown..."
}
```

**Response:**
```json
{
  "gameId": "550e8400-e29b-41d4-a716-446655440000",
  "name": "My Board Game",
  "status": "REGISTERED",
  "message": "Game successfully registered"
}
```

### Option B: RabbitMQ Registration

Publish to `game.events.topic` with routing key `game.registered`:

```json
{
  "eventType": "GAME_REGISTERED",
  "registrationId": "your-unique-uuid",
  "gameName": "My Board Game",
  "description": "A fun multiplayer board game",
  "version": "1.0.0",
  "frontendUrl": "http://localhost:3000",
  "availableAchievements": [
    { "code": "FIRST_WIN", "name": "First Victory", "description": "Win your first game" }
  ]
}
```

---

## Step 2: Implement Heartbeat

Send a heartbeat every 30 seconds to stay online:

```bash
POST http://localhost:8081/api/games/{gameId}/heartbeat
```

**Implementation Example (Spring Boot):**

```java
@Scheduled(fixedRate = 30000)
public void sendHeartbeat() {
    restTemplate.postForEntity(
        platformUrl + "/api/games/" + gameId + "/heartbeat",
        null, Void.class
    );
}
```

---

## Step 3: Publish Game Events

### When a Game Starts

Publish to `game.{your-game-type}.game_started`:

```json
{
  "gameId": "your-game-id",
  "gameType": "myboardgame",
  "playerIds": ["user1-uuid", "user2-uuid"],
  "timestamp": "2026-01-04T15:30:00"
}
```

### When a Game Ends

Publish to `game.{your-game-type}.game_ended`:

```json
{
  "gameId": "your-game-id",
  "gameType": "myboardgame",
  "winnerId": "user1-uuid",
  "loserId": "user2-uuid",
  "result": "WIN",
  "timestamp": "2026-01-04T16:00:00"
}
```

### When a Player Earns an Achievement

Publish to `game.{your-game-type}.achievement_acquired`:

```json
{
  "eventType": "ACHIEVEMENT_ACQUIRED",
  "playerId": "user1-uuid",
  "achievementId": "FIRST_WIN",
  "gameId": "your-game-id",
  "timestamp": "2026-01-04T16:00:00"
}
```

---

## Step 4: Use Platform Lobbies

### Create a Lobby

```bash
POST http://localhost:8081/api/lobby
Content-Type: application/json
Authorization: Bearer {jwt-token}

{
  "gameId": "your-game-id",
  "name": "Game Room 1",
  "minPlayers": 2,
  "maxPlayers": 4
}
```

### Get Players When Lobby Starts

Poll the lobby endpoint to know when `status` changes to `IN_GAME`:

```bash
GET http://localhost:8081/api/lobby/{lobbyId}
```

The `participantIds` array contains the player UUIDs for your game session.

---

## RabbitMQ Configuration

```yaml
spring:
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USER:guest}
    password: ${RABBITMQ_PASSWORD:guest}
```

### Exchange & Routing Keys

| Event | Routing Key |
|-------|-------------|
| Game Started | `game.{type}.game_started` |
| Game Ended | `game.{type}.game_ended` |
| Move Made | `game.{type}.move_made` |
| Achievement | `game.{type}.achievement_acquired` |
| Registration | `game.registered` |

---

## API Documentation

- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8081/api-docs
- **OpenAPI Spec File**: `/external-game-integration-api.yaml`

---

## Detailed Documentation

| Document | Description |
|----------|-------------|
| [GAME_INTEGRATION_GUIDE.md](./GAME_INTEGRATION_GUIDE.md) | Complete integration guide |
| [RABBITMQ_INTEGRATION_GUIDE.md](./RABBITMQ_INTEGRATION_GUIDE.md) | RabbitMQ messaging details |
| [external-game-integration-api.yaml](./backend/src/main/resources/external-game-integration-api.yaml) | Full OpenAPI specification |

---

## DDD Context Note

You are a **downstream bounded context** integrating with the ARC platform (upstream). 
We use the **Conformist** context mapping pattern - you conform to our:

1. **Open Host Service (OHS)**: REST API endpoints
2. **Published Language (PL)**: RabbitMQ event schemas

This means no Anti-Corruption Layer is needed on our side - all external games speak the same language defined by ARC.

---

## Need Help?

- Check the Swagger UI for interactive API documentation
- Review the complete guides linked above
- Contact the ARC Platform team at arc-platform@kdg.be
