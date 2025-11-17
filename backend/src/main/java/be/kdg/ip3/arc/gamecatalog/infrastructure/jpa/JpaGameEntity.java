package be.kdg.ip3.arc.gamecatalog.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameId;
import be.kdg.ip3.arc.gamecatalog.domain.GameStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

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

    @ElementCollection
    @CollectionTable(name = "game_achievements", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "achievement")
    private List<String> achievements;

    public JpaGameEntity() {
    }

    public JpaGameEntity(String id, String name, String description, String version,
                         String iconUrl, String gameUrl, GameStatus status,
                         LocalDateTime registeredAt, LocalDateTime lastHeartbeat,
                         List<String> achievements) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.status = status;
        this.registeredAt = registeredAt;
        this.lastHeartbeat = lastHeartbeat;
        this.achievements = achievements;
    }

    public static JpaGameEntity toEntity(Game game) {
        return new JpaGameEntity(
                game.getGameId().value(),
                game.getName(),
                game.getDescription(),
                game.getVersion(),
                game.getIconUrl(),
                game.getGameUrl(),
                game.getStatus(),
                game.getRegisteredAt(),
                game.getLastHeartbeat(),
                game.getAchievements()
        );
    }

    public static Game toDomain(JpaGameEntity entity) {
        return Game.reconstruct(
                new GameId(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                entity.getVersion(),
                entity.getIconUrl(),
                entity.getGameUrl(),
                entity.getStatus(),
                entity.getRegisteredAt(),
                entity.getLastHeartbeat(),
                entity.getAchievements()
        );
    }
}
