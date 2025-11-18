package be.kdg.ip3.arc.profile.api.dto;

public record UpdateProfileRequest(
        String displayName,
        String avatarUrl,
        String bio
) {
}
