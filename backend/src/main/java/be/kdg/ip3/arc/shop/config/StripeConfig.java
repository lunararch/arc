package be.kdg.ip3.arc.shop.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class StripeConfig {

    private static final Logger log = LoggerFactory.getLogger(StripeConfig.class);

    @Value("${stripe.api-key:}")
    private String apiKey;

    @Value("${stripe.webhook-secret:}")
    private String webhookSecret;

    @Value("${stripe.enabled:false}")
    private boolean enabled;

    @Value("${stripe.success-url:http://localhost/shop?success=true}")
    private String successUrl;

    @Value("${stripe.cancel-url:http://localhost/shop?canceled=true}")
    private String cancelUrl;

    @PostConstruct
    public void init() {
        if (enabled && apiKey != null && !apiKey.isBlank()) {
            Stripe.apiKey = apiKey;
            log.info("Stripe initialized successfully (Test Mode)");
        } else {
            log.warn("Stripe is disabled or API key not configured. Shop functionality will be limited.");
        }
    }

    public boolean isConfigured() {
        return enabled && apiKey != null && !apiKey.isBlank();
    }
}
