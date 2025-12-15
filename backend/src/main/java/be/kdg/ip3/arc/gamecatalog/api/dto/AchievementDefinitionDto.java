package be.kdg.ip3.arc.gamecatalog.api.dto;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;

public record AchievementDefinitionDto(
        String code,
        String name,
        String description,
        Integer creditReward
) {
    public static AchievementDefinitionDto from(AchievementDefinition definition) {
        return new AchievementDefinitionDto(
                definition.getCode(),
                definition.getName(),
                definition.getDescription(),
                definition.getCreditReward()
        );
    }
    
    public AchievementDefinition toDomain() {
        return new AchievementDefinition(code, name, description, creditReward != null ? creditReward : 50);
    }
}
