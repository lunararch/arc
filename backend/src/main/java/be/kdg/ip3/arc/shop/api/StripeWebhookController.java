package be.kdg.ip3.arc.shop.api;

import be.kdg.ip3.arc.shop.application.ShopService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class StripeWebhookController {

    private static final Logger log = LoggerFactory.getLogger(StripeWebhookController.class);

    private final ShopService shopService;

    public StripeWebhookController(ShopService shopService) {
        this.shopService = shopService;
    }

    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        log.debug("Received Stripe webhook");
        shopService.handleWebhookEvent(payload, sigHeader);
        return ResponseEntity.ok("Webhook processed");
    }
}
