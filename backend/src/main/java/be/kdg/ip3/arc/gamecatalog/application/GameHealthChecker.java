package be.kdg.ip3.arc.gamecatalog.application;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.Set;

@Service
@EnableScheduling
public class GameHealthChecker {
    private static final Logger log = LoggerFactory.getLogger(GameHealthChecker.class);

    // Valid hosts for local development (*.localhost)
    private static final Set<String> LOCAL_HOSTS = Set.of(
            "localhost",
            "tictactoe.localhost",
            "showcase.localhost",
            "go.localhost",
            "rolit.localhost",
            "blokus.localhost"
    );

    // Valid hosts for deployed environment (*.ip14.be)
    private static final Set<String> DEPLOYED_HOSTS = Set.of(
            "ip14.be",
            "tictactoe.ip14.be",
            "showcase.ip14.be",
            "go.ip14.be",
            "rolit.ip14.be",
            "blokus.ip14.be"
    );

    private final GameCatalogService gameCatalogService;
    private final RestTemplate restTemplate;

    @Value("${LOCAL_DEVELOPMENT:#{null}}")
    private String localDevelopment;

    @Value("${healthcheck.proxy-url:http://nginx-proxy:80}")
    private String proxyUrl;

    public GameHealthChecker(GameCatalogService gameCatalogService, RestTemplateBuilder restTemplateBuilder) {
        this.gameCatalogService = gameCatalogService;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(2000);
        requestFactory.setReadTimeout(2000);
        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> requestFactory)
                .build();
    }

    private boolean isLocalDevelopment() {
        return localDevelopment != null && !localDevelopment.isBlank();
    }

    @Scheduled(fixedDelay = 120000, initialDelay = 10000)
    public void checkAllGamesHealth() {
        List<Game> games = gameCatalogService.getAllGamesInternal();

        log.info("Checking health for {} registered games (mode: {})", games.size(), isLocalDevelopment() ? "LOCAL/PROXY" : "DEPLOYED/DIRECT");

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

            // Validate that the host is in the allowed list (local or deployed)
            boolean isValidHost = LOCAL_HOSTS.contains(gameHost) || DEPLOYED_HOSTS.contains(gameHost);

            if (!isValidHost) {
                log.info("Game '{}' health check failed: Unknown host '{}' (expected *.localhost or *.ip14.be)",
                        game.getName(), gameHost);
                return;
            }

            // Validate scheme
            String scheme = gameUri.getScheme();
            if (scheme == null || (!scheme.equals("http") && !scheme.equals("https"))) {
                log.info("Game '{}' health check failed: Invalid scheme '{}' in URL", game.getName(), scheme);
                return;
            }

            // Determine health check URL and method based on configuration
            String healthCheckUrl;
            HttpHeaders headers = new HttpHeaders();

            if (isLocalDevelopment()) {
                // For Docker local development: route through nginx-proxy
                // Use nginx-proxy:80 as the actual target, but set Host header to route correctly
                healthCheckUrl = proxyUrl + "/actuator/health";
                headers.set("Host", gameHost);
                log.debug("Using proxy for health check: {} with Host header: {}", healthCheckUrl, gameHost);
            } else {
                // For Kubernetes deployment: use the game's public URL directly via ingress
                // The game URL is already the public URL (e.g., https://go.ip14.be)
                // Just append /actuator/health to it
                healthCheckUrl = gameUrl + "/actuator/health";
                log.debug("Using public URL for health check: {}", healthCheckUrl);
            }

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

