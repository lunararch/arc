package be.kdg.ip3.arc.messaging.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class GameRegisteredEvent {
    private String eventType;
    private LocalDateTime timestamp;
    private String registrationId;
    private String frontendUrl;
    private String pictureUrl;
    private String gameName;
    private String description;
    private String version;
    private String rules;

    @JsonProperty("availableAchievements")
    private List<AchievementInfo> availableAchievements;

    protected GameRegisteredEvent() {
    } // for JPA

    public GameRegisteredEvent(String eventType, LocalDateTime timestamp, String registrationId,
                               String frontendUrl, String pictureUrl, String gameName,
                               String description, String version, List<AchievementInfo> availableAchievements,
                               String rules) {
        this.eventType = eventType;
        this.timestamp = timestamp;
        this.registrationId = registrationId;
        this.frontendUrl = frontendUrl;
        this.pictureUrl = pictureUrl;
        this.gameName = gameName;
        this.description = description;
        this.version = version;
        this.availableAchievements = availableAchievements;
        this.rules = rules;
    }

    @Getter
    public static class AchievementInfo {
        private String code;
        private String name;
        private String description;

        protected AchievementInfo() {
        } // for JPA

        public AchievementInfo(String code, String name, String description) {
            this.code = code;
            this.name = name;
            this.description = description;
        }
    }
}
