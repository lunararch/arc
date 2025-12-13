package be.kdg.ip3.arc.profile.shared;

import be.kdg.ip3.arc.profile.domain.Profile;

import java.util.List;

public interface ProfileFacade {

    Profile getProfileById(ProfileId id);

    Profile getProfileByUsername(String username);

    Profile getCurrentProfile();

    List<Profile> searchUsers(String query, int limit);
}
