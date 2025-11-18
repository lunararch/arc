package be.kdg.ip3.arc.profile.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaProfileRepository extends JpaRepository<JpaProfileEntity, String> {
    Optional<JpaProfileEntity> findByUsername(String username);
    Optional<JpaProfileEntity> findByKeycloakId(String keycloakId);
}
