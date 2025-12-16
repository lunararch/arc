package be.kdg.ip3.arc.profile.api.dto;

public record UpdatePrivacySettingsRequest(
        boolean bioPublic,
        boolean statisticsPublic,
        boolean achievementsPublic
) {
}
