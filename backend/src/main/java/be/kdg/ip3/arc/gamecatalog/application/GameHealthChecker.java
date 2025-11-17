package be.kdg.ip3.arc.gamecatalog.application;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@EnableScheduling
public class GameHealthChecker {
    private static final Logger log = LoggerFactory.getLogger(GameHealthChecker.class);
    
    private final GameCatalogService gameCatalogService;
    private final RestTemplate restTemplate;

    public GameHealthChecker(GameCatalogService gameCatalogService, RestTemplateBuilder restTemplateBuilder) {
        this.gameCatalogService = gameCatalogService;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(2000);
        requestFactory.setReadTimeout(2000);
        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> requestFactory)
                .build();
    }

    @Scheduled(fixedDelay = 120000, initialDelay = 10000)
    public void checkAllGamesHealth() {
        List<Game> games = gameCatalogService.getAllGamesInternal();
        
        log.info("Checking health for {} registered games", games.size());
        
        for (Game game : games) {
            checkGameHealth(game);
        }
    }

    private void checkGameHealth(Game game) {
        try {
            String healthUrl = game.getGameUrl() + "/actuator/health";
            
            restTemplate.getForEntity(healthUrl, String.class);
            
            gameCatalogService.updateHeartbeat(game.getGameId().toString());
            log.info("Game '{}' is healthy", game.getName());
            
        } catch (Exception e) {
            log.info("Game '{}' health check failed: {}", game.getName(), e.getMessage());
        }
    }
}
