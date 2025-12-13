package be.kdg.ip3.arc.gamecatalog.api.dto;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;

public record AchievementDefinitionDto(
        String code,
        String name,
        String description
) {
    public static AchievementDefinitionDto from(AchievementDefinition definition) {
        return new AchievementDefinitionDto(
                definition.getCode(),
                definition.getName(),
                definition.getDescription()
        );
    }
    
    public AchievementDefinition toDomain() {
        return new AchievementDefinition(code, name, description);
    }
}
