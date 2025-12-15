package be.kdg.ip3.arc.achievementstore.config;

import be.kdg.ip3.arc.achievementstore.application.AchievementStoreService;
import be.kdg.ip3.arc.achievementstore.domain.StoreItemCategory;
import be.kdg.ip3.arc.achievementstore.domain.StoreItemRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

@Configuration
public class AchievementStoreDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(AchievementStoreDataInitializer.class);

    @Bean
    public CommandLineRunner initializeStoreItems(AchievementStoreService storeService,
                                                  StoreItemRepository storeItemRepository,
                                                  ObjectMapper objectMapper) {
        return args -> {
            if (!storeItemRepository.findAllActive().isEmpty()) {
                log.info("Store items already exist, skipping initialization");
                return;
            }

            log.info("🛒 Initializing achievement store from achievementStore.json...");

            try {
                ClassPathResource resource = new ClassPathResource("achievementStore.json");
                JsonNode rootNode = objectMapper.readTree(resource.getInputStream());

                int totalItems = 0;

                for (StoreItemCategory category : StoreItemCategory.values()) {
                    String categoryKey = category.name();

                    if (rootNode.has(categoryKey)) {
                        JsonNode itemsArray = rootNode.get(categoryKey);
                        int sortOrder = 1;

                        for (JsonNode itemNode : itemsArray) {
                            String name = itemNode.get("name").asText();
                            String link = itemNode.get("link").asText();
                            String description = itemNode.get("description").asText();
                            int price = itemNode.get("price").asInt();

                            storeService.createItem(
                                    name,
                                    description,
                                    category,
                                    price,
                                    link,
                                    link,
                                    category == StoreItemCategory.PROFILE_BACKGROUND
                                            ? "url('" + link + "')"
                                            : null,
                                    sortOrder++
                            );

                            totalItems++;
                        }

                        log.info("  ✓ Loaded {} {} items", itemsArray.size(), category);
                    }
                }

                log.info("✅ Achievement store initialized with {} items from JSON!", totalItems);

            } catch (IOException e) {
                log.error("❌ Failed to load achievementStore.json", e);
                log.warn("⚠️  Store will be empty. Add achievementStore.json to resources folder.");
            }
        };
    }
}
