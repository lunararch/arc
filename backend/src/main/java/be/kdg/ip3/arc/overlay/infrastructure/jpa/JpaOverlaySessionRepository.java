package be.kdg.ip3.arc.overlay.infrastructure.jpa;

import be.kdg.ip3.arc.overlay.domain.overlay.OverlayState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaOverlaySessionRepository extends JpaRepository<JpaOverlaySessionEntity, String> {

    Optional<JpaOverlaySessionEntity> findByUserId(String userId);

    Optional<JpaOverlaySessionEntity> findByUserIdAndState(String userId, OverlayState state);

    Optional<JpaOverlaySessionEntity> findByUserIdAndStateNot(String userId, OverlayState state);

    boolean existsByUserId(String userId);
}
