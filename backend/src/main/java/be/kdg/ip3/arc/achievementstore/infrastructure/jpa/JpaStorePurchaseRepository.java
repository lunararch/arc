package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaStorePurchaseRepository extends JpaRepository<JpaStorePurchaseEntity, String> {

    List<JpaStorePurchaseEntity> findByProfileId(String profileId);

    boolean existsByProfileIdAndItemId(String profileId, String itemId);

    @Query("SELECT p.itemId FROM JpaStorePurchaseEntity p WHERE p.profileId = :profileId")
    List<String> findItemIdsByProfileId(String profileId);
}
