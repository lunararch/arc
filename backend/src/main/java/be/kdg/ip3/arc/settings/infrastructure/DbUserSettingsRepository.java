package be.kdg.ip3.arc.settings.infrastructure;

import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.settings.domain.UserSettings;
import be.kdg.ip3.arc.settings.domain.UserSettingsRepository;
import be.kdg.ip3.arc.settings.infrastructure.jpa.JpaUserSettingsEntity;
import be.kdg.ip3.arc.settings.infrastructure.jpa.JpaUserSettingsRepository;
import be.kdg.ip3.arc.settings.shared.UserSettingsId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbUserSettingsRepository implements UserSettingsRepository {

    private final JpaUserSettingsRepository jpaRepository;

    public DbUserSettingsRepository(JpaUserSettingsRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public UserSettings save(UserSettings settings) {
        JpaUserSettingsEntity entity = JpaUserSettingsEntity.fromDomain(settings);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<UserSettings> findById(UserSettingsId id) {
        return jpaRepository.findById(id.id()).map(JpaUserSettingsEntity::toDomain);
    }

    @Override
    public Optional<UserSettings> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileId(profileId.id()).map(JpaUserSettingsEntity::toDomain);
    }

    @Override
    public void delete(UserSettings settings) {
        JpaUserSettingsEntity entity = JpaUserSettingsEntity.fromDomain(settings);
        jpaRepository.delete(entity);
    }
}
