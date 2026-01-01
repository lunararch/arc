# ARC Platform — Game Integration Guide

**Version 1.0** | **Last Updated: January 2026**

Welcome to the Arc platform integration guide. This document provides everything you need to integrate your game into
our multi-game platform, including automatic registration, achievements, rules, and AI chatbot integration.

---

## Table of Contents

1. [Overview](#1-overview)
2. [Prerequisites](#2-prerequisites)
3. [Project Structure Requirements](#3-project-structure-requirements)
4. [Game Registration (Auto-Registration)](#4-game-registration-auto-registration)
5. [Achievement Integration](#5-achievement-integration)
6. [Rules Integration](#6-rules-integration)
7. [AI Chatbot Integration](#7-ai-chatbot-integration)
8. [ARC Platform APIs](#8-arc-platform-apis)
9. [Complete Integration Checklist](#9-complete-integration-checklist)
10. [Troubleshooting](#10-troubleshooting)

---

## 1. Overview

The ARC platform is a centralized gaming hub that allows players to discover, play, and track achievements across
multiple games. Games communicate with ARC using:

- **RabbitMQ** for event-driven communication (registration, game events)
- **REST APIs** for data retrieval and operations
- **File-based resources** for achievements, rules, and documentation

### Architecture Flow

```
Game Service ──(RabbitMQ)──> ARC Platform ──(REST API)──> Frontend
     │                            │
     └─ achievements.json         └─ Database (games, achievements, stats)
     └─ rules.md
     └─ game-info.pdf (optional)
```

---

## 2. Prerequisites

### 2.1 Technology Stack

Your game service must support:

- **Java Spring Boot** (recommended) or any language with RabbitMQ client support
- **RabbitMQ** messaging (AMQP protocol)
- **REST API** capabilities (for health checks)

### 2.2 Required Dependencies

For Java/Spring Boot projects, include:

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-amqp'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'com.fasterxml.jackson.core:jackson-databind'
}
```

### 2.3 Environment Configuration

Configure the following in your `application.yml`:

```yaml
spring:
  application:
    name: your-game-name
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USERNAME:guest}
    password: ${RABBITMQ_PASSWORD:guest}

server:
  port: 8080  # or your preferred port
```

---

## 3. Project Structure Requirements

Your game project must include the following resources:

```
your-game/
├── backend/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/yourcompany/yourgame/
│           │       ├── application/
│           │       │   ├── GameRegistrationService.java
│           │       │   ├── AchievementLoader.java
│           │       │   └── RulesLoader.java
│           │       ├── config/
│           │       │   └── RabbitMQConfig.java
│           │       └── messaging/
│           │           └── events/
│           │               └── GameRegisteredMessage.java
│           └── resources/
│               ├── achievements.json      ⬅️ REQUIRED
│               ├── rules.md               ⬅️ OPTIONAL but RECOMMENDED
│               ├── game-info.pdf          ⬅️ OPTIONAL (for AI chatbot)
│               └── application.yml
└── frontend/
    └── (your game UI)
```

---

## 4. Game Registration (Auto-Registration)

### 4.1 Overview

Games auto-register with ARC on startup by publishing a `GameRegisteredMessage` via RabbitMQ. ARC consumes this message
and stores your game in its catalog.

### 4.2 RabbitMQ Configuration

Create a RabbitMQ configuration class:

```java
@Configuration
public class RabbitMQConfig {
    
    @Bean
    public TopicExchange gameExchange() {
        return new TopicExchange("game.exchange", true, false);
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }
    
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
```

### 4.3 GameRegisteredMessage

Create a message class:

```java
public class GameRegisteredMessage {
    private String name;
    private String displayName;
    private int minPlayers;
    private int maxPlayers;
    private String imageUrl;
    private String description;
    private List<String> achievements;  // JSON strings
    private String rules;               // Markdown content
    
    // Constructor
    public static GameRegisteredMessage create(
            String name,
            String displayName,
            int minPlayers,
            int maxPlayers,
            String imageUrl,
            String description,
            List<String> achievements,
            String rules) {
        GameRegisteredMessage msg = new GameRegisteredMessage();
        msg.name = name;
        msg.displayName = displayName;
        msg.minPlayers = minPlayers;
        msg.maxPlayers = maxPlayers;
        msg.imageUrl = imageUrl;
        msg.description = description;
        msg.achievements = achievements;
        msg.rules = rules;
        return msg;
    }
    
    // Getters and setters...
}
```

### 4.4 GameRegistrationService

Implement auto-registration on startup:

```java
@Service
public class GameRegistrationService {
    
    private final RabbitTemplate rabbitTemplate;
    private final AchievementLoader achievementLoader;
    private final RulesLoader rulesLoader;
    
    @Autowired
    public GameRegistrationService(
            RabbitTemplate rabbitTemplate,
            AchievementLoader achievementLoader,
            RulesLoader rulesLoader) {
        this.rabbitTemplate = rabbitTemplate;
        this.achievementLoader = achievementLoader;
        this.rulesLoader = rulesLoader;
    }
    
    @EventListener(ApplicationReadyEvent.class)
    public void attemptRegistration() {
        GameRegisteredMessage message = GameRegisteredMessage.create(
            "your-game-name",           // Unique identifier (kebab-case)
            "Your Game Display Name",   // Human-readable name
            2,                          // Minimum players
            4,                          // Maximum players
            "https://example.com/your-game-image.png",
            "A fun strategic game where players compete...",
            achievementLoader.getAchievements(),  // From achievements.json
            rulesLoader.getRules()               // From rules.md
        );
        
        rabbitTemplate.convertAndSend(
            "game.exchange",
            "game.registered",
            message
        );
        
        System.out.println("Game registration message sent to ARC");
    }
}
```

### 4.5 Registration Message Fields

| Field          | Type           | Required | Description                                                 |
|----------------|----------------|----------|-------------------------------------------------------------|
| `name`         | String         | ✅        | Unique game identifier (kebab-case, e.g., `tic-tac-toe`)    |
| `displayName`  | String         | ✅        | Human-readable game name (e.g., `Tic Tac Toe`)              |
| `minPlayers`   | int            | ✅        | Minimum number of players (typically 2)                     |
| `maxPlayers`   | int            | ✅        | Maximum number of players                                   |
| `imageUrl`     | String         | ✅        | URL to game thumbnail/logo (for catalog display)            |
| `description`  | String         | ✅        | Brief game description (1-2 sentences)                      |
| `achievements` | List\<String\> | ⚠️       | List of achievement JSON strings (optional but recommended) |
| `rules`        | String         | ⚠️       | Game rules in Markdown format (optional but recommended)    |

---

## 5. Achievement Integration

### 5.1 File Location

Create `achievements.json` in `src/main/resources/`:

```
src/main/resources/achievements.json
```

### 5.2 Achievement Format

Each achievement must follow this JSON structure:

```json
[
  {
    "id": "first-win",
    "name": "First Victory",
    "description": "Win your first game",
    "icon": "🏆",
    "points": 10,
    "condition": {
      "type": "WIN_COUNT",
      "threshold": 1
    }
  },
  {
    "id": "speed-demon",
    "name": "Speed Demon",
    "description": "Win a game in under 2 minutes",
    "icon": "⚡",
    "points": 25,
    "condition": {
      "type": "WIN_TIME",
      "threshold": 120
    }
  }
]
```

### 5.3 Achievement Fields

| Field         | Type   | Required | Description                                |
|---------------|--------|----------|--------------------------------------------|
| `id`          | String | ✅        | Unique achievement identifier (kebab-case) |
| `name`        | String | ✅        | Display name of the achievement            |
| `description` | String | ✅        | What the player must do to unlock          |
| `icon`        | String | ✅        | Emoji or icon identifier                   |
| `points`      | int    | ✅        | Point value (typically 10-100)             |
| `condition`   | Object | ✅        | Achievement unlock condition               |

### 5.4 Common Condition Types

- `WIN_COUNT`: Win X games
- `LOSS_COUNT`: Lose X games (rare, but possible)
- `WIN_TIME`: Win within X seconds
- `PERFECT_GAME`: Win without opponent scoring
- `STREAK`: Win X games in a row
- `CUSTOM`: Custom condition (implement your own logic)

### 5.5 AchievementLoader

Create a loader to read achievements:

```java
@Component
public class AchievementLoader {
    
    private static final String ACHIEVEMENTS_FILE = "achievements.json";
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public List<String> getAchievements() {
        try {
            InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream(ACHIEVEMENTS_FILE);
            
            if (inputStream == null) {
                System.err.println("achievements.json not found");
                return List.of();
            }
            
            JsonNode root = objectMapper.readTree(inputStream);
            List<String> achievements = new ArrayList<>();
            
            for (JsonNode node : root) {
                achievements.add(node.toString());
            }
            
            return achievements;
        } catch (IOException e) {
            System.err.println("Failed to load achievements: " + e.getMessage());
            return List.of();
        }
    }
}
```

---

## 6. Rules Integration

### 6.1 File Location

Create `rules.md` in `src/main/resources/`:

```
src/main/resources/rules.md
```

### 6.2 Rules Format

Write your rules in **Markdown** format with clear structure:

```markdown
# Your Game Name — Complete Rules

## 1. Overview

Brief introduction to your game, its history, and strategic depth.

## 2. Game Materials

### 2.1 The Board

- **Dimensions**: X × Y grid
- **Special markers**: Description of starting positions, etc.

### 2.2 Game Pieces

- **Player 1**: Description
- **Player 2**: Description

## 3. Basic Rules

### 3.1 Setup

How the game begins...

### 3.2 Turn Structure

How players take turns...

## 4. Winning Conditions

How to win the game...

## 5. Special Rules

Any edge cases, advanced mechanics, etc.

## 6. Variants

Alternative play modes (optional)

## 7. Implementation Tips

Technical notes for developers (optional)
```

### 6.3 Markdown Best Practices

- Use `#` for main sections, `##` for subsections, `###` for sub-subsections
- Use **bold** for emphasis on key terms
- Use bullet lists (`-`) for itemized information
- Use numbered lists (`1.`, `2.`) for sequential steps
- Use code blocks (` ``` `) for technical examples
- Include visual diagrams using ASCII art or Mermaid (if supported)

### 6.4 RulesLoader

Create a loader to read rules:

```java
@Component
public class RulesLoader {
    
    private static final String RULES_FILE = "rules.md";
    
    public String getRules() {
        try {
            InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream(RULES_FILE);
            
            if (inputStream == null) {
                System.err.println("rules.md not found");
                return null;
            }
            
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Failed to load rules: " + e.getMessage());
            return null;
        }
    }
}
```

---

## 7. AI Chatbot Integration

### 7.1 Overview

The ARC platform includes an AI chatbot that can answer questions about your game. To enable this, provide a
comprehensive game information document.

### 7.2 File Location

Create `game-info.pdf` (or `game-info.md`) in `src/main/resources/`:

```
src/main/resources/game-info.pdf
```

### 7.3 Content Guidelines

Your game information document should include:

1. **Complete Rules** (same as `rules.md`, but more detailed)
2. **Strategy Tips** — Common strategies and tactics
3. **FAQ** — Frequently asked questions
4. **Terminology** — Glossary of game-specific terms
5. **History** — Background and origins of the game (if applicable)
6. **Variants** — Alternative rule sets and play modes
7. **Example Games** — Annotated example games showing key concepts

### 7.4 Format Recommendations

- **PDF**: Best for rich formatting, diagrams, and images
- **Markdown**: Easier to maintain, but less visual
- **Text**: Simple but limited formatting

The AI chatbot will parse and index this document to answer player questions like:

- "How do I win at Chess?"
- "What's the best opening move in Go?"
- "Can you explain the Ko rule in Go?"

### 7.5 Uploading to ARC (Manual Step)

Currently, game info documents must be uploaded manually:

1. Save your `game-info.pdf` or `game-info.md`
2. Contact the ARC platform administrators
3. Provide the file for chatbot indexing

**Future:** This process will be automated via an upload API endpoint.

---

## 8. ARC Platform APIs

### 8.1 Base URL

```
https://arc-platform.example.com/api
```

For local development:

```
http://localhost:8082/api
```

### 8.2 Game Catalog APIs

#### Get All Games

```http
GET /api/games
```

**Response:**

```json
[
  {
    "id": 1,
    "name": "tic-tac-toe",
    "displayName": "Tic Tac Toe",
    "minPlayers": 2,
    "maxPlayers": 2,
    "imageUrl": "https://...",
    "description": "Classic 3x3 grid game..."
  }
]
```

#### Get Game by ID

```http
GET /api/games/{gameId}
```

#### Get Game Rules

```http
GET /api/games/{gameId}/rules
```

**Response:** Plain text (Markdown content)

### 8.3 Achievement APIs

#### Get Achievements for Game

```http
GET /api/achievements?gameName={game-name}
```

**Response:**

```json
[
  {
    "id": 1,
    "achievementId": "first-win",
    "name": "First Victory",
    "description": "Win your first game",
    "icon": "🏆",
    "points": 10,
    "secret": false,
    "gameName": "tic-tac-toe"
  }
]
```

#### Get User Achievements

```http
GET /api/achievements/user/{userId}
```

### 8.4 Lobby APIs

#### Create Lobby

```http
POST /api/lobbies
Content-Type: application/json

{
  "gameName": "your-game-name",
  "maxPlayers": 4,
  "isPrivate": false
}
```

#### Join Lobby

```http
POST /api/lobbies/{lobbyId}/join
```

#### Get Lobby Status

```http
GET /api/lobbies/{lobbyId}
```

### 8.5 Statistics APIs

#### Get User Statistics

```http
GET /api/statistics/user/{userId}
```

#### Get Game Statistics

```http
GET /api/statistics/game/{gameName}
```

### 8.6 Health Check API

Your game service should expose:

```http
GET /actuator/health
```

**Response:**

```json
{
  "status": "UP"
}
```

This allows ARC to monitor your game service health.

---

## 9. Complete Integration Checklist

Use this checklist to ensure complete integration:

### Files & Resources

- [ ] `achievements.json` created in `src/main/resources/`
- [ ] `rules.md` created in `src/main/resources/`
- [ ] `game-info.pdf` created (optional, for AI chatbot)
- [ ] `application.yml` configured with RabbitMQ settings

### Code Components

- [ ] `RabbitMQConfig.java` — RabbitMQ exchange and template configuration
- [ ] `GameRegisteredMessage.java` — Registration message class
- [ ] `AchievementLoader.java` — Loads achievements from JSON
- [ ] `RulesLoader.java` — Loads rules from Markdown
- [ ] `GameRegistrationService.java` — Sends registration on startup

### Configuration

- [ ] RabbitMQ host/port configured
- [ ] Game name (unique identifier) chosen
- [ ] Game display name defined
- [ ] Player count (min/max) specified
- [ ] Game image URL provided
- [ ] Game description written

### Testing

- [ ] Game service starts without errors
- [ ] Registration message sent to RabbitMQ on startup
- [ ] Game appears in ARC catalog (`GET /api/games`)
- [ ] Achievements visible in ARC (`GET /api/achievements?gameName=...`)
- [ ] Rules retrievable via API (`GET /api/games/{id}/rules`)
- [ ] Health check endpoint responds (`GET /actuator/health`)

### Documentation

- [ ] Integration guide reviewed
- [ ] Team members trained on ARC integration
- [ ] Game-specific documentation updated

---

## 10. Troubleshooting

### Game Not Appearing in Catalog

**Problem:** After starting your game service, it doesn't appear in the ARC catalog.

**Solutions:**

1. Check RabbitMQ connection:
   ```bash
   docker logs <rabbitmq-container>
   ```
2. Verify message was sent:
   ```
   Look for "Game registration message sent to ARC" in your logs
   ```
3. Check ARC logs for consumption errors:
   ```bash
   docker logs <arc-backend-container>
   ```
4. Ensure routing key is exactly `"game.registered"`

### Achievements Not Loading

**Problem:** Achievements are empty or not showing up.

**Solutions:**

1. Verify `achievements.json` exists in `src/main/resources/`
2. Check JSON syntax is valid (use a JSON validator)
3. Ensure `AchievementLoader` is marked with `@Component`
4. Check application logs for `"Failed to load achievements"`

### Rules Not Displaying

**Problem:** Rules endpoint returns 404 or empty content.

**Solutions:**

1. Verify `rules.md` exists in `src/main/resources/`
2. Ensure `RulesLoader` is marked with `@Component`
3. Check that rules content is UTF-8 encoded
4. Verify GameRegistrationService includes `rulesLoader.getRules()`

### RabbitMQ Connection Failed

**Problem:** `ConnectException` or `IOException` when sending messages.

**Solutions:**

1. Verify RabbitMQ is running:
   ```bash
   docker ps | grep rabbitmq
   ```
2. Check connection details in `application.yml`
3. Ensure network connectivity between services
4. Verify credentials (username/password)

### Game Service Health Check Failing

**Problem:** ARC reports game service as "DOWN".

**Solutions:**

1. Add Spring Boot Actuator dependency:
   ```gradle
   implementation 'org.springframework.boot:spring-boot-starter-actuator'
   ```
2. Enable health endpoint in `application.yml`:
   ```yaml
   management:
     endpoints:
       web:
         exposure:
           include: health
   ```
3. Restart game service

---

**Happy Integrating! 🎮**
