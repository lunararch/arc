package be.kdg.ip3.arc.gamecatalog.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "games")
@Getter
public class JpaGameEntity {
    @Id
    private String id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String version;

    private String iconUrl;

    @Column(nullable = false)
    private String gameUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status;

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    @Column(nullable = false)
    private LocalDateTime lastHeartbeat;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "currency", length = 3)
    private String currency;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "game_achievement_definitions", joinColumns = @JoinColumn(name = "game_id"))
    private List<JpaAchievementDefinition> achievementDefinitions = new ArrayList<>();

    @Column(columnDefinition = "text")
    private String rules;

    public JpaGameEntity() {
    } // for JPA

    public JpaGameEntity(String id, String name, String description, String version,
                         String iconUrl, String gameUrl, GameStatus status,
                         LocalDateTime registeredAt, LocalDateTime lastHeartbeat,
                         List<JpaAchievementDefinition> achievementDefinitions,
                         BigDecimal price, String currency, String rules) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.status = status;
        this.registeredAt = registeredAt;
        this.lastHeartbeat = lastHeartbeat;
        this.achievementDefinitions = achievementDefinitions != null ? achievementDefinitions : new ArrayList<>();
        this.price = price;
        this.currency = currency;
        this.rules = rules;
    }

    public static JpaGameEntity toEntity(Game game) {
        List<JpaAchievementDefinition> jpaAchievements = game.getAchievementDefinitions().stream()
                .map(JpaAchievementDefinition::fromDomain)
                .collect(Collectors.toList());

        return new JpaGameEntity(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getVersion(),
                game.getIconUrl(),
                game.getGameUrl(),
                game.getStatus(),
                game.getRegisteredAt().dateTime(),
                game.getLastHeartbeat().dateTime(),
                jpaAchievements,
                game.getPrice(),
                game.getCurrency(),
                game.getRules()
        );
    }

    public static Game toDomain(JpaGameEntity entity) {
        List<AchievementDefinition> achievements = entity.getAchievementDefinitions().stream()
                .map(JpaAchievementDefinition::toDomain)
                .collect(Collectors.toList());

        return Game.reconstruct(
                new GameId(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                entity.getVersion(),
                entity.getIconUrl(),
                entity.getGameUrl(),
                entity.getStatus(),
                ArcDateTime.of(entity.getRegisteredAt()),
                ArcDateTime.of(entity.getLastHeartbeat()),
                achievements,
                entity.getPrice(),
                entity.getCurrency(),
                entity.getRules()
        );
    }
}
