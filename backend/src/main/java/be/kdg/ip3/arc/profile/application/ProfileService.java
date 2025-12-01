package be.kdg.ip3.arc.profile.application;

import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileId;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import be.kdg.ip3.arc.profile.exceptions.ProfileNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProfileService {
    
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public Profile getProfileById(String id) {
        return profileRepository.findById(id)
            .or(() -> profileRepository.findByKeycloakId(id))
            .orElseThrow(() -> new ProfileNotFoundException("Profile with ID or Keycloak ID " + id + " not found"));
    }

    public Profile getProfileByUsername(String username) {
        return profileRepository.findByUsername(username)
                .orElseThrow(() -> new ProfileNotFoundException("Profile with username " + username + " not found"));
    }

    public List<Profile> searchUsers(String query, int limit) {
        String currentUsername = getCurrentUsername();
        return profileRepository.searchByUsername(query, limit + 1).stream()
                .filter(profile -> !profile.getUsername().equals(currentUsername))
                .limit(limit)
                .toList();
    }

    public Profile getCurrentProfile() {
        String username = getCurrentUsername();
        
        return profileRepository.findByUsername(username)
                .orElseGet(() -> {
                    Profile newProfile = createProfileFromToken();
                    return profileRepository.save(newProfile);
                });
    }

    private Profile createProfileFromToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        ProfileId profileId = ProfileId.of("profile-" + UUID.randomUUID());
        String keycloakId = jwt.getSubject();
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        String firstName = jwt.getClaimAsString("given_name");
        String lastName = jwt.getClaimAsString("family_name");
        
        String displayName = (firstName != null && !firstName.isEmpty()) 
            ? firstName 
            : username;
        
        return new Profile(
                profileId,
                keycloakId,
                username,
                email,
                displayName,
                firstName,
                lastName,
                null,
                null,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt)) {
            throw new RuntimeException("No authenticated user found");
        }
        
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String username = jwt.getClaimAsString("preferred_username");
        
        if (username == null || username.isEmpty()) {
            throw new RuntimeException("Username not found in token");
        }
        
        return username;
    }

    public Profile updateCurrentProfile(String displayName, String avatarUrl, String bio) {
        String username = getCurrentUsername();
        Profile profile = profileRepository.findByUsername(username)
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found for user " + username));
        
        if (displayName != null) {
            profile.placeDisplayName(displayName);
        }
        if (avatarUrl != null) {
            profile.placeAvatarUrl(avatarUrl);
        }
        if (bio != null) {
            profile.placeBio(bio);
        }
        
        profile.updatedAt();
        
        return profileRepository.save(profile);
    }
}
