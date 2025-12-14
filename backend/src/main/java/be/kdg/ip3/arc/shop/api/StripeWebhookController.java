package be.kdg.ip3.arc.shop.api;

import be.kdg.ip3.arc.shop.application.ShopService;
import be.kdg.ip3.arc.shop.exceptions.PaymentProcessingException;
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
        try {
            log.debug("Received Stripe webhook");
            shopService.handleWebhookEvent(payload, sigHeader);
            return ResponseEntity.ok("Webhook processed");
        } catch (PaymentProcessingException e) {
            log.error("Failed to process Stripe webhook: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Webhook processing failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error processing Stripe webhook", e);
            return ResponseEntity.internalServerError().body("Internal error");
        }
    }
}
