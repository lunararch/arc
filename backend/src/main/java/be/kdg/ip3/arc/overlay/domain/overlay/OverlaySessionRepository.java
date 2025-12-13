package be.kdg.ip3.arc.overlay.domain.overlay;

import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface OverlaySessionRepository {

    OverlaySession save(OverlaySession session);

    Optional<OverlaySession> findById(LobbyId sessionId);

    Optional<OverlaySession> findActiveByUserId(ProfileId userId);

    Optional<OverlaySession> findByUserId(ProfileId userId);

    void delete(OverlaySession session);

    boolean existsByUserId(ProfileId userId);
}
