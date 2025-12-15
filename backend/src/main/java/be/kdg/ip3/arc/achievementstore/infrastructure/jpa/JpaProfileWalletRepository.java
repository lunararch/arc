package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaProfileWalletRepository extends JpaRepository<JpaProfileWalletEntity, String> {

    Optional<JpaProfileWalletEntity> findByProfileId(String profileId);
}
