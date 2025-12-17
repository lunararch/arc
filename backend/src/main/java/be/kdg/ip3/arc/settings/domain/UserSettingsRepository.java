package be.kdg.ip3.arc.settings.domain;

import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.settings.shared.UserSettingsId;

import java.util.Optional;

public interface UserSettingsRepository {
    UserSettings save(UserSettings settings);
    Optional<UserSettings> findById(UserSettingsId id);
    Optional<UserSettings> findByProfileId(ProfileId profileId);
    void delete(UserSettings settings);
}
