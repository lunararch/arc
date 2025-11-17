package be.kdg.ip3.arc.gamecatalog.api.dto;

import lombok.Getter;

@Getter
public class GameRegistrationResponse {
    private String gameId;
    private String name;
    private String status;
    private String message;

    public GameRegistrationResponse() {
    }

    public GameRegistrationResponse(String gameId, String name, String status, String message) {
        this.gameId = gameId;
        this.name = name;
        this.status = status;
        this.message = message;
    }
}
