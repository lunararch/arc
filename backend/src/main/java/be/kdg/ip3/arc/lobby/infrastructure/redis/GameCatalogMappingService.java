package be.kdg.ip3.arc.lobby.infrastructure.redis;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class GameCatalogMappingService {
    private static final Logger log = LoggerFactory.getLogger(GameCatalogMappingService.class);
    private static final String KEY_PREFIX = "game:catalog:";
    private static final long TTL_DAYS = 7;

    private final StringRedisTemplate redisTemplate;

    public GameCatalogMappingService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void storeCatalogMapping(GameId externalGameId, GameId catalogGameId) {
        if (externalGameId == null || catalogGameId == null) {
            log.warn("Cannot store null mapping: externalGameId={}, catalogGameId={}", externalGameId, catalogGameId);
            return;
        }
        
        String key = KEY_PREFIX + externalGameId;
        redisTemplate.opsForValue().set(key, catalogGameId.id(), TTL_DAYS, TimeUnit.DAYS);
        log.debug("Stored catalog mapping: {} -> {}", externalGameId, catalogGameId);
    }

    public String getCatalogGameId(String externalGameId) {
        if (externalGameId == null) {
            return null;
        }
        
        String key = KEY_PREFIX + externalGameId;
        String catalogGameId = redisTemplate.opsForValue().get(key);
        log.debug("Retrieved catalog mapping for {}: {}", externalGameId, catalogGameId);
        return catalogGameId;
    }

    public void removeCatalogMapping(String externalGameId) {
        if (externalGameId == null) {
            return;
        }
        
        String key = KEY_PREFIX + externalGameId;
        redisTemplate.delete(key);
        log.debug("Removed catalog mapping for {}", externalGameId);
    }
}
