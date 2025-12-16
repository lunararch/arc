package be.kdg.ip3.arc.profile.api;

import be.kdg.ip3.arc.profile.api.dto.*;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileDto> getCurrentUserProfile() {
        return ResponseEntity.ok(ProfileDto.from(profileService.getCurrentProfile()));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileDto> updateCurrentUserProfile(@RequestBody UpdateProfileRequest updateRequest) {
        var updatedProfile = profileService.updateCurrentProfile(
                updateRequest.displayName(),
                updateRequest.avatarUrl(),
                updateRequest.bio()
        );
        return ResponseEntity.ok(ProfileDto.from(updatedProfile));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublicProfileDto> getProfileById(@PathVariable String id) {
        ProfileId profileId = ProfileId.of(id);
        Profile profile = profileService.getProfileById(profileId);
        boolean isFriend = profileService.isCurrentUserFriendsWith(profileId);
        boolean isOwnProfile = profileService.isCurrentUserProfile(profileId);
        return ResponseEntity.ok(PublicProfileDto.from(profile, isFriend, isOwnProfile));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<PublicProfileDto> getProfileByUsername(@PathVariable String username) {
        Profile profile = profileService.getProfileByUsername(username);
        ProfileId profileId = profile.getId();
        boolean isFriend = profileService.isCurrentUserFriendsWith(profileId);
        boolean isOwnProfile = profileService.isCurrentUserProfile(profileId);
        return ResponseEntity.ok(PublicProfileDto.from(profile, isFriend, isOwnProfile));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProfileDto>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        var profiles = profileService.searchUsers(query, limit);
        var dtos = profiles.stream()
                .map(ProfileDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/me/privacy")
    public ResponseEntity<PrivacySettingsDto> getPrivacySettings() {
        Profile profile = profileService.getCurrentProfile();
        return ResponseEntity.ok(PrivacySettingsDto.from(profile));
    }

    @PutMapping("/me/privacy")
    public ResponseEntity<PrivacySettingsDto> updatePrivacySettings(@RequestBody UpdatePrivacySettingsRequest request) {
        Profile updatedProfile = profileService.updatePrivacySettings(
                request.bioPublic(),
                request.statisticsPublic(),
                request.achievementsPublic()
        );
        return ResponseEntity.ok(PrivacySettingsDto.from(updatedProfile));
    }
}
