package be.kdg.ip3.arc.chatbot.api;

import be.kdg.ip3.arc.chatbot.api.dto.ChatbotRequest;
import be.kdg.ip3.arc.chatbot.api.dto.ChatbotResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {
    
    private static final Logger log = LoggerFactory.getLogger(ChatbotController.class);
    
    @Value("${chatbot.url}")
    private String chatbotUrl;
    
    @Value("${chatbot.team-number}")
    private int teamNumber;
    
    private final RestTemplate restTemplate;
    
    public ChatbotController() {
        this.restTemplate = new RestTemplate();
    }
    
    @PostMapping("/chat")
    public ResponseEntity<ChatbotResponse> chat(@Valid @RequestBody ChatbotRequest request) {
        try {
            log.info("Proxying chatbot request for game: {}, question: {}", 
                    request.getGameName(), request.getQuestion());
            
            if (request.getTeamNumber() == 0) {
                request.setTeamNumber(teamNumber);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<ChatbotRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<ChatbotResponse> response = restTemplate.postForEntity(
                    chatbotUrl + "/chat",
                    entity,
                    ChatbotResponse.class
            );
            
            log.info("Chatbot responded with status: {}", response.getStatusCode());
            return response;
            
        } catch (Exception e) {
            log.error("Error communicating with chatbot service: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to communicate with chatbot service: " + e.getMessage());
        }
    }
}
