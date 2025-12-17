package be.kdg.ip3.arc.gamecatalog.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class GameRegistrationRequest {
    @NotBlank(message = "Game name is required")
    private String name;

    @NotBlank(message = "Game description is required")
    private String description;

    @NotBlank(message = "Game version is required")
    private String version;

    private String iconUrl;

    @NotBlank(message = "Game URL is required")
    private String gameUrl;

    private List<AchievementDefinitionDto> achievements;

    @PositiveOrZero(message = "Price must be zero or positive")
    private BigDecimal price;

    private String currency;

    private String rules;


    public GameRegistrationRequest() {
    }

    public GameRegistrationRequest(String name, String description, String version,
                                   String iconUrl, String gameUrl, List<AchievementDefinitionDto> achievements,
                                   BigDecimal price, String currency, String rules) {
        this.name = name;
        this.description = description;
        this.version = version;
        this.iconUrl = iconUrl;
        this.gameUrl = gameUrl;
        this.achievements = achievements;
        this.price = price;
        this.currency = currency;
        this.rules = rules;
    }
}
