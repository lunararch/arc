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
    private String localWebhookSecret;

    @Value("${stripe.enabled:false}")
    private boolean enabled;

    @Value("${stripe.success-url:http://localhost?view=store&success=true}")
    private String localSuccessUrl;

    @Value("${stripe.cancel-url:http://localhost?view=store&canceled=true}")
    private String localCancelUrl;

    @Value("${stripe.deployed.webhook-secret:whsec_EwiX9p8m36EyIebf2UnBBnaRBlLicPva}")
    private String deployedWebhookSecret;

    @Value("${stripe.deployed.success-url:https://ip14.be?view=store&success=true}")
    private String deployedSuccessUrl;

    @Value("${stripe.deployed.cancel-url:https://ip14.be?view=store&canceled=true}")
    private String deployedCancelUrl;

    @Value("${LOCAL_DEVELOPMENT:#{null}}")
    private String localDevelopment;

    @PostConstruct
    public void init() {
        if (enabled && apiKey != null && !apiKey.isBlank()) {
            Stripe.apiKey = apiKey;
            log.info("Stripe initialized successfully (Test Mode)");
            log.info("🌐 Environment: {} (Success URL: {})", isLocalDevelopment() ? "LOCAL" : "DEPLOYED", getSuccessUrl());
        } else {
            log.warn("Stripe is disabled or API key not configured. Shop functionality will be limited.");
        }
    }

    public boolean isLocalDevelopment() {
        return localDevelopment != null && !localDevelopment.isBlank();
    }

    public String getSuccessUrl() {
        return isLocalDevelopment() ? localSuccessUrl : deployedSuccessUrl;
    }

    public String getCancelUrl() {
        return isLocalDevelopment() ? localCancelUrl : deployedCancelUrl;
    }

    public String getWebhookSecret() {
        return isLocalDevelopment() ? localWebhookSecret : deployedWebhookSecret;
    }

    public boolean isConfigured() {
        return enabled && apiKey != null && !apiKey.isBlank();
    }
}
