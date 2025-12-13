package be.kdg.ip3.arc.gamecatalog.infrastructure.jpa;

import be.kdg.ip3.arc.gamecatalog.domain.AchievementDefinition;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
public class JpaAchievementDefinition {
    
    @Column(name = "code", nullable = false)
    private String code;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "description", length = 500)
    private String description;

    protected JpaAchievementDefinition() {
    } //for JPA

    public JpaAchievementDefinition(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static JpaAchievementDefinition fromDomain(AchievementDefinition definition) {
        return new JpaAchievementDefinition(
                definition.getCode(),
                definition.getName(),
                definition.getDescription()
        );
    }

    public AchievementDefinition toDomain() {
        return new AchievementDefinition(code, name, description);
    }
}
