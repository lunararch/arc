package be.kdg.ip3.arc.shop.api.dto;

public record CheckoutResponse(
        String checkoutUrl,
        String sessionId
) {
}
