package be.kdg.ip3.arc.chatbot.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class ChatbotRequest {
    
    @NotBlank(message = "Question is required")
    private String question;
    
    @JsonProperty("team_number")
    private int teamNumber;
    
    @NotBlank(message = "Game name is required")
    @JsonProperty("game_name")
    private String gameName;
    
    @NotBlank(message = "User ID is required")
    @JsonProperty("user_id")
    private String userId;
    
    public ChatbotRequest() {
    }
    
    public ChatbotRequest(String question, int teamNumber, String gameName, String userId) {
        this.question = question;
        this.teamNumber = teamNumber;
        this.gameName = gameName;
        this.userId = userId;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setTeamNumber(int teamNumber) {
        this.teamNumber = teamNumber;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
