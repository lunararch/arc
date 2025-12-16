package be.kdg.ip3.arc.profile.api.dto;

import be.kdg.ip3.arc.profile.domain.Profile;

public record PrivacySettingsDto(
        boolean bioPublic,
        boolean statisticsPublic,
        boolean achievementsPublic
) {
    public static PrivacySettingsDto from(Profile profile) {
        return new PrivacySettingsDto(
                profile.isBioPublic(),
                profile.isStatisticsPublic(),
                profile.isAchievementsPublic()
        );
    }
}
