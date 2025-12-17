package be.kdg.ip3.arc.settings.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaUserSettingsRepository extends JpaRepository<JpaUserSettingsEntity, String> {
    Optional<JpaUserSettingsEntity> findByProfileId(String profileId);
}
