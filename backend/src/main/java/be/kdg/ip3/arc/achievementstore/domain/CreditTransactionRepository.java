package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.CreditTransactionId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.List;
import java.util.Optional;

public interface CreditTransactionRepository {

    CreditTransaction save(CreditTransaction transaction);

    Optional<CreditTransaction> findById(CreditTransactionId id);

    List<CreditTransaction> findByProfileId(ProfileId profileId);

    List<CreditTransaction> findByProfileIdOrderByCreatedAtDesc(ProfileId profileId, int limit);
}
