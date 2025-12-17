package be.kdg.ip3.arc.settings.api.dto;

public record UpdatePrivacySettingsRequest(
        boolean bioPublic,
        boolean statisticsPublic,
        boolean achievementsPublic
) {
}
