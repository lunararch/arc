package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaProfileCustomizationRepository extends JpaRepository<JpaProfileCustomizationEntity, String> {
}
