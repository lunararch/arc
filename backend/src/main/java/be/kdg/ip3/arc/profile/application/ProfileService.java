package be.kdg.ip3.arc.profile.application;

import be.kdg.ip3.arc.auth.application.AuthenticationFacade;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import be.kdg.ip3.arc.profile.exceptions.ProfileNotFoundException;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProfileService implements ProfileFacade {
    
    private final ProfileRepository profileRepository;
    private final AuthenticationFacade authenticationFacade;

    public ProfileService(ProfileRepository profileRepository, AuthenticationFacade authenticationFacade) {
        this.profileRepository = profileRepository;
        this.authenticationFacade = authenticationFacade;
    }

    public Profile getProfileById(ProfileId id) {
        return profileRepository.findById(id.id())
                .or(() -> profileRepository.findByKeycloakId(id.id()))
            .orElseThrow(() -> new ProfileNotFoundException("Profile with ID or Keycloak ID " + id + " not found"));
    }

    public Profile getProfileByUsername(String username) {
        return profileRepository.findByUsername(username)
                .orElseThrow(() -> new ProfileNotFoundException("Profile with username " + username + " not found"));
    }

    public List<Profile> searchUsers(String query, int limit) {
        String currentUsername = getCurrentUsername();
        return profileRepository.searchByUsernameExcludingUser(query, currentUsername, limit);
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
        String keycloakId = authenticationFacade.getCurrentUserId();
        String username = authenticationFacade.getCurrentUsername();
        String email = authenticationFacade.getClaimAsString("email");
        String firstName = authenticationFacade.getClaimAsString("given_name");
        String lastName = authenticationFacade.getClaimAsString("family_name");
        
        String displayName = (firstName != null && !firstName.isEmpty()) 
            ? firstName 
            : username;
        
        return new Profile(
                keycloakId,
                username,
                email,
                displayName,
                firstName,
                lastName,
                null,
                null,
                ArcDateTime.now(),
                ArcDateTime.now()
        );
    }

    private String getCurrentUsername() {
        return authenticationFacade.getCurrentUsername();
    }

    public Profile updateCurrentProfile(String displayName, String avatarUrl, String bio) {
        String username = getCurrentUsername();
        Profile profile = profileRepository.findByUsername(username)
                .orElseThrow(() -> new ProfileNotFoundException("Profile not found for user " + username));
        
        if (displayName != null) {
            profile.updateDisplayName(displayName);
        }
        if (avatarUrl != null) {
            profile.updateAvatarUrl(avatarUrl);
        }
        if (bio != null) {
            profile.updateBio(bio);
        }
        
        return profileRepository.save(profile);
    }
}
