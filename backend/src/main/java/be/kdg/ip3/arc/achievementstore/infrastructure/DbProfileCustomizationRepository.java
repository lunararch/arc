package be.kdg.ip3.arc.achievementstore.infrastructure;

import be.kdg.ip3.arc.achievementstore.domain.ProfileCustomization;
import be.kdg.ip3.arc.achievementstore.domain.ProfileCustomizationRepository;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaProfileCustomizationEntity;
import be.kdg.ip3.arc.achievementstore.infrastructure.jpa.JpaProfileCustomizationRepository;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbProfileCustomizationRepository implements ProfileCustomizationRepository {

    private final JpaProfileCustomizationRepository jpaRepository;

    public DbProfileCustomizationRepository(JpaProfileCustomizationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProfileCustomization save(ProfileCustomization customization) {
        JpaProfileCustomizationEntity entity = JpaProfileCustomizationEntity.fromDomain(customization);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<ProfileCustomization> findByProfileId(ProfileId profileId) {
        return jpaRepository.findById(profileId.id()).map(JpaProfileCustomizationEntity::toDomain);
    }

    @Override
    public void delete(ProfileId profileId) {
        jpaRepository.deleteById(profileId.id());
    }
}
