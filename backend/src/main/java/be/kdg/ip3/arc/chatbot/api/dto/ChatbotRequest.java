package be.kdg.ip3.arc.chatbot.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
    
    public String getQuestion() {
        return question;
    }
    
    public void setQuestion(String question) {
        this.question = question;
    }
    
    public int getTeamNumber() {
        return teamNumber;
    }
    
    public void setTeamNumber(int teamNumber) {
        this.teamNumber = teamNumber;
    }
    
    public String getGameName() {
        return gameName;
    }
    
    public void setGameName(String gameName) {
        this.gameName = gameName;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
}
