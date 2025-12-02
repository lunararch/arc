package be.kdg.ip3.arc.profile.infrastructure.jpa;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JpaProfileRepository extends JpaRepository<JpaProfileEntity, String> {
    Optional<JpaProfileEntity> findByUsername(String username);
    Optional<JpaProfileEntity> findByKeycloakId(String keycloakId);

    @Query("SELECT p FROM JpaProfileEntity p WHERE (LOWER(p.username) LIKE LOWER(CONCAT('%', :pattern, '%')) OR LOWER(p.displayName) LIKE LOWER(CONCAT('%', :pattern, '%'))) AND p.username <> :excludeUsername")
    List<JpaProfileEntity> searchByUsernameOrDisplayNameExcludingUser(@Param("pattern") String pattern, @Param("excludeUsername") String excludeUsername, Pageable pageable);
}
