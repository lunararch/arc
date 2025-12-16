package be.kdg.ip3.arc.profile.api.dto;

import be.kdg.ip3.arc.profile.domain.Profile;

public record ProfileDto(
        String id,
        String keycloakId,
        String username,
        String email,
        String displayName,
        String firstName,
        String lastName,
        String avatarUrl,
        String bio,
        boolean bioPublic,
        boolean statisticsPublic,
        boolean achievementsPublic
) {
    public static ProfileDto from(Profile profile) {
        return new ProfileDto(
                profile.getId().id(),
                profile.getKeycloakId(),
                profile.getUsername(),
                profile.getEmail(),
                profile.getDisplayName(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getAvatarUrl(),
                profile.getBio(),
                profile.isBioPublic(),
                profile.isStatisticsPublic(),
                profile.isAchievementsPublic()
        );
    }
}
