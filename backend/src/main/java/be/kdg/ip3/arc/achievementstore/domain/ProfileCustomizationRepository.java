package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.Optional;

public interface ProfileCustomizationRepository {

    ProfileCustomization save(ProfileCustomization customization);

    Optional<ProfileCustomization> findByProfileId(ProfileId profileId);

    void delete(ProfileId profileId);
}
