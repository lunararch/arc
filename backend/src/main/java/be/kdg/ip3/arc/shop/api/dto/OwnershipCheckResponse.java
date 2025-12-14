package be.kdg.ip3.arc.shop.api.dto;

public record OwnershipCheckResponse(
        String gameId,
        boolean owned
) {
}
