package be.kdg.ip3.arc.chatbot.api;

import be.kdg.ip3.arc.auth.application.AuthenticationFacade;
import be.kdg.ip3.arc.chatbot.api.dto.ChatbotRequest;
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
    private final AuthenticationFacade authenticationFacade;
    
    public ChatbotController(AuthenticationFacade authenticationFacade) {
        this.restTemplate = new RestTemplate();
        this.authenticationFacade = authenticationFacade;
    }
    
    @PostMapping("/chat/stream")
    public ResponseEntity<String> chat(@Valid @RequestBody ChatbotRequest request) {
        try {
            String currentUserId = authenticationFacade.getCurrentUserId();
            request.setUserId(currentUserId);
            
            log.info("Proxying chatbot request for game: {}, question: {}, user: {}", 
                    request.getGameName(), request.getQuestion(), currentUserId);
            
            if (request.getTeamNumber() == 0) {
                request.setTeamNumber(teamNumber);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<ChatbotRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                    chatbotUrl + "/chat/stream",
                    entity,
                    String.class
            );
            
            log.info("Chatbot responded with status: {}", response.getStatusCode());
            
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(MediaType.TEXT_PLAIN);
            
            return ResponseEntity.ok()
                    .headers(responseHeaders)
                    .body(response.getBody());
            
        } catch (Exception e) {
            log.error("Error communicating with chatbot service: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to communicate with chatbot service: " + e.getMessage());
        }
    }
}
