package be.kdg.ip3.arc.overlay.infrastructure;

import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySession;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlaySessionRepository;
import be.kdg.ip3.arc.overlay.domain.overlay.OverlayState;
import be.kdg.ip3.arc.overlay.infrastructure.jpa.JpaOverlaySessionEntity;
import be.kdg.ip3.arc.overlay.infrastructure.jpa.JpaOverlaySessionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbOverlaySessionRepository implements OverlaySessionRepository {

    private final JpaOverlaySessionRepository jpaRepository;

    public DbOverlaySessionRepository(JpaOverlaySessionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public OverlaySession save(OverlaySession session) {
        JpaOverlaySessionEntity entity = JpaOverlaySessionEntity.fromDomain(session);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<OverlaySession> findById(String sessionId) {
        return jpaRepository.findById(sessionId)
                .map(JpaOverlaySessionEntity::toDomain);
    }

    @Override
    public Optional<OverlaySession> findActiveByUserId(String userId) {
        return jpaRepository.findByUserIdAndState(userId, OverlayState.ACTIVE)
                .map(JpaOverlaySessionEntity::toDomain);
    }

    @Override
    public Optional<OverlaySession> findByUserId(String userId) {
        return jpaRepository.findByUserId(userId)
                .map(JpaOverlaySessionEntity::toDomain);
    }

    @Override
    public void delete(OverlaySession session) {
        JpaOverlaySessionEntity entity = JpaOverlaySessionEntity.fromDomain(session);
        jpaRepository.delete(entity);
    }

    @Override
    public boolean existsByUserId(String userId) {
        return jpaRepository.existsByUserId(userId);
    }
}
