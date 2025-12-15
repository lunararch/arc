package be.kdg.ip3.arc.gamecatalog.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

@Embeddable
@Getter
public class JpaAchievementDefinition {
    
    @Column(name = "code", nullable = false)
    private String code;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "credit_reward")
    private int creditReward;

    protected JpaAchievementDefinition() {
    } //for JPA

    public JpaAchievementDefinition(String code, String name, String description, int creditReward) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.creditReward = creditReward;
    }

    public static JpaAchievementDefinition fromDomain(AchievementDefinition definition) {
        return new JpaAchievementDefinition(
                definition.getCode(),
                definition.getName(),
                definition.getDescription(),
                definition.getCreditReward()
        );
    }

    public AchievementDefinition toDomain() {
        return new AchievementDefinition(code, name, description, creditReward);
    }
}
