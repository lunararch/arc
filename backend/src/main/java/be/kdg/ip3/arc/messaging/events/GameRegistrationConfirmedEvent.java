package be.kdg.ip3.arc.messaging.events;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
public class GameRegistrationConfirmedEvent {
    private String eventType;
    private LocalDateTime timestamp;
    private String registrationId;
    private String gameId;
    private String gameName;
    private String message;

    protected GameRegistrationConfirmedEvent() {
    } // for JPA

    public GameRegistrationConfirmedEvent(String registrationId, String gameId, String gameName, String message) {
        this.eventType = "GAME_REGISTRATION_CONFIRMED";
        this.timestamp = LocalDateTime.now();
        this.registrationId = registrationId;
        this.gameId = gameId;
        this.gameName = gameName;
        this.message = message;
    }
}
