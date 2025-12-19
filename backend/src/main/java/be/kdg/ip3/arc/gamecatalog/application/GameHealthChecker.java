package be.kdg.ip3.arc.gamecatalog.application;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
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
            // Validate the game URL format first
            String gameUrl = game.getGameUrl();
            if (gameUrl == null || gameUrl.isBlank()) {
                log.info("Game '{}' health check failed: Empty game URL", game.getName());
                return;
            }

            // Try to parse as URI - will throw exception if completely malformed
            URI gameUri;
            try {
                gameUri = URI.create(gameUrl);
            } catch (Exception e) {
                log.info("Game '{}' health check failed: Malformed URL '{}'", game.getName(), gameUrl);
                return;
            }

            // Extract and validate the host
            String gameHost = gameUri.getHost();
            if (gameHost == null || gameHost.isBlank()) {
                log.info("Game '{}' health check failed: No host in URL '{}'", game.getName(), gameUrl);
                return;
            }

            // Only allow known game subdomains: tictactoe.localhost, showcase.localhost
            // Or the main platform: localhost
            // This prevents checking arbitrary or malformed URLs
            //TODO linkjes voor health check
            boolean isValidHost = gameHost.equals("localhost")
                    || gameHost.equals("ip14")
                    || gameHost.equals("tictactoe.localhost")
                    || gameHost.equals("showcase.localhost")
                    || gameHost.equals("go.localhost")
                    || gameHost.equals("rolit.localhost")
                    || gameHost.equals("blokus.localhost")
                    || gameHost.equals("tictactoe.ip14")
                    || gameHost.equals("showcase.ip14")
                    || gameHost.equals("go.ip14")
                    || gameHost.equals("blokus.ip14")
                    || gameHost.equals("rolit.ip14");

            if (!isValidHost) {
                log.info("Game '{}' health check failed: Unknown host '{}' (expected localhost, tictactoe.localhost, or showcase.localhost)",
                        game.getName(), gameHost);
                return;
            }

            // Validate scheme
            String scheme = gameUri.getScheme();
            if (scheme == null || (!scheme.equals("http") && !scheme.equals("https"))) {
                log.info("Game '{}' health check failed: Invalid scheme '{}' in URL", game.getName(), scheme);
                return;
            }

            // For Docker internal network, route through nginx-proxy
            // Use nginx-proxy:80 as the actual target, but set Host header to route correctly
            String healthCheckUrl = "http://nginx-proxy:80/actuator/health";

            // Set the Host header to match the game's subdomain for proper routing
            HttpHeaders headers = new HttpHeaders();
            headers.set("Host", gameHost);

            HttpEntity<String> entity = new HttpEntity<>(headers);
            var response = restTemplate.exchange(healthCheckUrl, HttpMethod.GET, entity, String.class);

            // Verify we got a successful response
            if (response.getStatusCode().is2xxSuccessful()) {
                gameCatalogService.updateHeartbeat(game.getGameId());
                log.info("Game '{}' is healthy (via {})", game.getName(), gameHost);
            } else {
                log.info("Game '{}' health check failed: HTTP {}", game.getName(), response.getStatusCode());
            }

        } catch (Exception e) {
            log.info("Game '{}' health check failed: {}", game.getName(), e.getMessage());
        }
    }
}
