package be.kdg.ip3.arc.profile.api.dto;

import be.kdg.ip3.arc.profile.domain.Profile;

public record PublicProfileDto(
        String id,
        String username,
        String displayName,
        String avatarUrl,
        String email,
        String firstName,
        String lastName,
        String bio,
        boolean canViewBio,
        boolean canViewStatistics,
        boolean canViewAchievements,
        boolean isFriend,
        boolean isOwnProfile
) {

    public static PublicProfileDto from(Profile profile, boolean isFriend, boolean isOwnProfile) {
        boolean canViewBio = isOwnProfile || profile.isBioPublic() || isFriend;
        boolean canViewStatistics = isOwnProfile || profile.isStatisticsPublic() || isFriend;
        boolean canViewAchievements = isOwnProfile || profile.isAchievementsPublic() || isFriend;

        return new PublicProfileDto(
                profile.getId().id(),
                profile.getUsername(),
                profile.getDisplayName(),
                profile.getAvatarUrl(),
                profile.getEmail(),
                profile.getFirstName(),
                profile.getLastName(),
                canViewBio ? profile.getBio() : null,
                canViewBio,
                canViewStatistics,
                canViewAchievements,
                isFriend,
                isOwnProfile
        );
    }
}
