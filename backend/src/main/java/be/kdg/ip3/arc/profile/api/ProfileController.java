package be.kdg.ip3.arc.profile.api;

import be.kdg.ip3.arc.profile.api.dto.ProfileDto;
import be.kdg.ip3.arc.profile.api.dto.UpdateProfileRequest;
import be.kdg.ip3.arc.profile.application.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<ProfileDto> getProfileById(@PathVariable String id) {
        return ResponseEntity.ok(ProfileDto.from(profileService.getProfileById(id)));
    }
}
