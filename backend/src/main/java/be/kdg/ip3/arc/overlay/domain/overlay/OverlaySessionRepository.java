package be.kdg.ip3.arc.overlay.domain.overlay;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface OverlaySessionRepository {

    OverlaySession save(OverlaySession session);

    Optional<OverlaySession> findById(String sessionId);

    Optional<OverlaySession> findActiveByUserId(String userId);

    Optional<OverlaySession> findByUserId(String userId);

    void delete(OverlaySession session);

    boolean existsByUserId(String userId);
}
