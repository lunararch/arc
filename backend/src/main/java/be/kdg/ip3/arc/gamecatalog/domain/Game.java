package be.kdg.ip3.arc.gamecatalog.domain;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Entity
public class Game {
    private final GameId gameId;
    private final String name;
    private String description;
    private String version;
    private String iconUrl;
    private String gameUrl;
    private GameStatus status;
    private final ArcDateTime registeredAt;
    private ArcDateTime lastHeartbeat;
    private List<AchievementDefinition> achievementDefinitions;
    public static final BigDecimal DEFAULT_PRICE = new BigDecimal("9.99");
    public static final String DEFAULT_CURRENCY = "EUR";
    private String rules;

    public static final int HEARTBEAT_TIMEOUT_MINUTES = 5;
    private BigDecimal price;
    private String currency;

    private Game(GameId gameId, String name, String description, String version,
                 String iconUrl, String gameUrl, GameStatus status,
                 ArcDateTime registeredAt, ArcDateTime lastHeartbeat,
                 List<AchievementDefinition> achievementDefinitions,
                 BigDecimal price, String currency, String rules) {
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.status = status;
        this.registeredAt = registeredAt;
        this.lastHeartbeat = lastHeartbeat;
        this.achievementDefinitions = achievementDefinitions != null ? new ArrayList<>(achievementDefinitions) : new ArrayList<>();
        this.price = price != null ? price : DEFAULT_PRICE;
        this.currency = currency != null ? currency : DEFAULT_CURRENCY;
        this.rules = rules;
    }

    public static Game create(String name, String description, String version,
                              String iconUrl, String gameUrl, List<AchievementDefinition> achievementDefinitions,
                              BigDecimal price, String currency) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Game name cannot be null or empty");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Game name cannot exceed 100 characters");
        }
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("Game version cannot be null or empty");
        }
        if (gameUrl == null || gameUrl.isBlank()) {
            throw new IllegalArgumentException("Game URL cannot be null or empty");
        }
        if (isInvalidUrl(gameUrl)) {
            throw new IllegalArgumentException("Game URL must be a valid URL");
        }
        if (iconUrl != null && !iconUrl.isBlank() && isInvalidUrl(iconUrl)) {
            throw new IllegalArgumentException("Icon URL must be a valid URL");
        }
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        return new Game(
                GameId.generate(),
                name.trim(),
                description != null ? description.trim() : "",
                version.trim(),
                iconUrl,
                gameUrl.trim(),
                GameStatus.ACTIVE,
                ArcDateTime.now(),
                ArcDateTime.now(),
                achievementDefinitions,
                price,
                currency,
                null
        );
    }

    public static Game reconstruct(GameId gameId, String name, String description, String version,
                                   String iconUrl, String gameUrl, GameStatus status,
                                   ArcDateTime registeredAt, ArcDateTime lastHeartbeat,
                                   List<AchievementDefinition> achievementDefinitions,
                                   BigDecimal price, String currency, String rules) {
        return new Game(gameId, name, description, version, iconUrl, gameUrl,
                status, registeredAt, lastHeartbeat, achievementDefinitions, price, currency, rules);
    }

    private static boolean isInvalidUrl(String url) {
        return url == null || (!url.startsWith("http://") && !url.startsWith("https://"));
    }

    public void deactivate() {
        this.status = GameStatus.INACTIVE;
    }

    public void updateHeartbeat() {
        this.lastHeartbeat = ArcDateTime.now();
        this.status = GameStatus.ACTIVE;
    }

    public boolean isOnline() {
        return status == GameStatus.ACTIVE && ArcDateTime.isAfter(lastHeartbeat, ArcDateTime.addMinutes(ArcDateTime.now(), -HEARTBEAT_TIMEOUT_MINUTES));
    }

    public void updateDetails(String description, String version, String iconUrl,
                              String gameUrl, List<AchievementDefinition> achievementDefinitions) {
        if (version == null || version.isBlank()) {
            throw new IllegalArgumentException("Game version cannot be null or empty");
        }
        if (gameUrl == null || gameUrl.isBlank()) {
            throw new IllegalArgumentException("Game URL cannot be null or empty");
        }
        if (isInvalidUrl(gameUrl)) {
            throw new IllegalArgumentException("Game URL must be a valid URL");
        }
        if (iconUrl != null && !iconUrl.isBlank() && isInvalidUrl(iconUrl)) {
            throw new IllegalArgumentException("Icon URL must be a valid URL");
        }

        this.description = description != null ? description.trim() : "";
        this.version = version.trim();
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl.trim();
        this.achievementDefinitions = achievementDefinitions != null ? new ArrayList<>(achievementDefinitions) : new ArrayList<>();
        this.lastHeartbeat = ArcDateTime.now();
    }

    public List<AchievementDefinition> getAchievementDefinitions() {
        return Collections.unmodifiableList(achievementDefinitions);
    }

    public void updatePrice(BigDecimal price, String currency) {
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price != null ? price : DEFAULT_PRICE;
        this.currency = currency != null ? currency : DEFAULT_CURRENCY;
    }

    public boolean isFree() {
        return this.price == null || this.price.compareTo(BigDecimal.ZERO) == 0;
    }

    public long getPriceInCents() {
        BigDecimal priceToConvert = this.price != null ? this.price : DEFAULT_PRICE;
        return priceToConvert.multiply(new BigDecimal("100")).longValue();
    }

    public Game updateRules(String rules) {
        if (rules == null || rules.equals(this.rules)) return this; //no change 
        this.rules = rules;
        this.lastHeartbeat = ArcDateTime.now();
        return this;
    }
}
