package be.kdg.ip3.arc.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${arc.api.version:1.0.0}")
    private String apiVersion;

    @Bean
    public OpenAPI arcPlatformOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
                .info(apiInfo())
                .externalDocs(externalDocumentation())
                .servers(servers())
                .tags(apiTags())
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, 
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token obtained from Keycloak authentication server. " +
                                                "External games should use the platform-backend client for service-to-service communication.")
                        )
                );
    }

    private Info apiInfo() {
        return new Info()
                .title("ARC Platform - Game Integration API")
                .description("""
                        # ARC Platform API for External Game Integration
                        
                        Welcome to the ARC Platform API documentation. This API enables external game developers to 
                        integrate their games into the ARC multi-game platform using the **Conformist** context mapping 
                        technique combined with **Open Host Service** and **Published Language** patterns.
                        
                        ## Domain-Driven Design Context
                        
                        As an external game developer, you are a **downstream bounded context** integrating with 
                        the ARC platform (upstream). We apply the **Conformist** pattern, meaning you must conform 
                        to our published interfaces:
                        
                        1. **Open Host Service (OHS)**: Our REST API endpoints documented here
                        2. **Published Language (PL)**: Our RabbitMQ message schemas
                        
                        This eliminates the need for an Anti-Corruption Layer (ACL) on the platform side.
                        
                        ## Integration Overview
                        
                        External games integrate with ARC through two main channels:
                        
                        ### 1. REST API (Open Host Service)
                        - **Game Registration**: Register your game with the platform
                        - **Health Checks**: Keep your game marked as online (heartbeat every 30s)
                        - **Lobby Management**: Create and manage game lobbies for matchmaking
                        - **Achievements**: Unlock achievements for players
                        
                        ### 2. RabbitMQ Messaging (Published Language)
                        - **Game Events**: Publish `GameStartedEvent`, `GameMoveMadeEvent`, `GameEndedEvent`
                        - **Achievement Events**: Publish `AchievementAcquiredEvent` when players earn achievements
                        - **Registration Events**: Auto-register via `GameRegisteredMessage`
                        
                        ## Authentication
                        
                        All API endpoints require JWT Bearer token authentication obtained from our Keycloak server.
                        
                        ## Quick Start
                        
                        1. **Register Your Game**: POST to `/api/games/register` or publish `GameRegisteredMessage`
                        2. **Implement Heartbeats**: POST to `/api/games/{gameId}/heartbeat` every 30 seconds
                        3. **Use Platform Lobbies**: Create lobbies via `/api/lobby` for matchmaking
                        4. **Publish Game Events**: Send events to RabbitMQ exchange `game.events.topic`
                        5. **Track Achievements**: Unlock via REST or RabbitMQ when earned
                        
                        ## Resources
                        
                        - **RabbitMQ Integration**: See [RABBITMQ_INTEGRATION_GUIDE.md](/RABBITMQ_INTEGRATION_GUIDE.md)
                        - **Complete Guide**: See [GAME_INTEGRATION_GUIDE.md](/GAME_INTEGRATION_GUIDE.md)
                        - **OpenAPI Spec**: Download [external-game-integration-api.yaml](/external-game-integration-api.yaml)
                        """)
                .version(apiVersion)
                .contact(new Contact()
                        .name("ARC Platform Team")
                        .email("devKdg@proton.me")
                        .url("https://ip14be"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }

    private ExternalDocumentation externalDocumentation() {
        return new ExternalDocumentation()
                .description("ARC Platform - Complete Game Integration Guide")
                .url("/docs/GAME_INTEGRATION_GUIDE.md");
    }

    private List<Server> servers() {
        return List.of(
                new Server()
                        .url("http://localhost:8081")
                        .description("Local Development Server"),
                new Server()
                        .url("http://localhost/api")
                        .description("Local Development via NGINX Proxy"),
                new Server()
                        .url("https://ip14be")
                        .description("Production Server")
        );
    }

    private List<Tag> apiTags() {
        return List.of(
                new Tag()
                        .name("Game Registration")
                        .description("""
                                Endpoints for registering external games with the ARC platform.
                                Games can register via REST API or RabbitMQ messaging.
                                Registration includes game metadata, achievements, and rules.
                                """),
                new Tag()
                        .name("Game Health")
                        .description("""
                                Health check endpoints for maintaining game online status.
                                Games should send heartbeats every 30 seconds to remain marked as online.
                                The platform automatically marks games as offline after 2 minutes without heartbeat.
                                """),
                new Tag()
                        .name("Game Catalog")
                        .description("""
                                Endpoints for querying registered games and their metadata.
                                Used by the platform frontend and can be used by external games to 
                                verify their registration status.
                                """),
                new Tag()
                        .name("Lobby Management")
                        .description("""
                                Endpoints for creating and managing game lobbies.
                                Lobbies are used to match players before starting a game.
                                External games should use these endpoints to coordinate multiplayer sessions.
                                """),
                new Tag()
                        .name("Achievements")
                        .description("""
                                Endpoints for managing player achievements.
                                External games should unlock achievements via REST API or RabbitMQ messaging
                                when players complete in-game objectives.
                                """),
                new Tag()
                        .name("RabbitMQ Integration")
                        .description("""
                                Documentation for RabbitMQ-based event integration.
                                External games publish events to notify the platform about game state changes.
                                This is the preferred method for real-time game event communication.
                                """)
        );
    }
}
