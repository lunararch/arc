package be.kdg.ip3.arc.achievementstore.infrastructure;

import be.kdg.ip3.arc.achievementstore.domain.CreditTransaction;
import be.kdg.ip3.arc.achievementstore.domain.CreditTransactionRepository;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaCreditTransactionEntity;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaCreditTransactionRepository;
import be.kdg.ip3.arc.achievementstore.shared.CreditTransactionId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbCreditTransactionRepository implements CreditTransactionRepository {

    private final JpaCreditTransactionRepository jpaRepository;

    public DbCreditTransactionRepository(JpaCreditTransactionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public CreditTransaction save(CreditTransaction transaction) {
        JpaCreditTransactionEntity entity = JpaCreditTransactionEntity.fromDomain(transaction);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<CreditTransaction> findById(CreditTransactionId id) {
        return jpaRepository.findById(id.id()).map(JpaCreditTransactionEntity::toDomain);
    }

    @Override
    public List<CreditTransaction> findByProfileId(ProfileId profileId) {
        return jpaRepository.findByProfileId(profileId.id()).stream()
                .map(JpaCreditTransactionEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<CreditTransaction> findByProfileIdOrderByCreatedAtDesc(ProfileId profileId, int limit) {
        return jpaRepository.findByProfileIdOrderByCreatedAtDesc(profileId.id(), PageRequest.of(0, limit)).stream()
                .map(JpaCreditTransactionEntity::toDomain)
                .collect(Collectors.toList());
    }
}
