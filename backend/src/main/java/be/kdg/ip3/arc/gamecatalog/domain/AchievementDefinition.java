package be.kdg.ip3.arc.gamecatalog.domain;

import lombok.Getter;

import java.util.Objects;

@Getter
public class AchievementDefinition {
    private final String code;
    private final String name;
    private final String description;

    public AchievementDefinition(String code, String name, String description) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Achievement code cannot be null or empty");
        }
        this.code = code.trim().toUpperCase();
        this.name = name != null ? name.trim() : code;
        this.description = description != null ? description.trim() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AchievementDefinition that = (AchievementDefinition) o;
        return Objects.equals(code, that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return "AchievementDefinition{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
