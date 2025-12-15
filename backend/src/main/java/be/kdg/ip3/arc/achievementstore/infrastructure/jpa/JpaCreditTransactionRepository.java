package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaCreditTransactionRepository extends JpaRepository<JpaCreditTransactionEntity, String> {

    List<JpaCreditTransactionEntity> findByProfileId(String profileId);

    List<JpaCreditTransactionEntity> findByProfileIdOrderByCreatedAtDesc(String profileId, Pageable pageable);
}
