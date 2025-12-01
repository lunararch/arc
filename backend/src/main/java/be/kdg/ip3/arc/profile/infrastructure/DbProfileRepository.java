package be.kdg.ip3.arc.profile.infrastructure;

import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;
import be.kdg.ip3.arc.profile.infrastructure.jpa.JpaProfileEntity;
import be.kdg.ip3.arc.profile.infrastructure.jpa.JpaProfileRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbProfileRepository implements ProfileRepository {

    private final JpaProfileRepository jpaProfileRepository;

    public DbProfileRepository(JpaProfileRepository jpaProfileRepository) {
        this.jpaProfileRepository = jpaProfileRepository;
    }

    @Override
    public Profile save(Profile profile) {
        JpaProfileEntity jpaProfileEntity = JpaProfileEntity.fromDomain(profile);
        return jpaProfileRepository.save(jpaProfileEntity).toDomain();
    }

    @Override
    public Optional<Profile> findById(String profileId) {
        return jpaProfileRepository.findById(profileId).map(JpaProfileEntity::toDomain);
    }

    @Override
    public Optional<Profile> findByUsername(String username) {
        return jpaProfileRepository.findByUsername(username).map(JpaProfileEntity::toDomain);
    }

    @Override
    public Optional<Profile> findByKeycloakId(String keycloakId) {
        return jpaProfileRepository.findByKeycloakId(keycloakId).map(JpaProfileEntity::toDomain);
    }

    @Override
    public List<Profile> searchByUsername(String usernamePattern, int limit) {
        return jpaProfileRepository.searchByUsernameOrDisplayName(usernamePattern, PageRequest.of(0, limit))
                .stream()
                .map(JpaProfileEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Profile profile) {
        JpaProfileEntity jpaProfileEntity = JpaProfileEntity.fromDomain(profile);
        jpaProfileRepository.delete(jpaProfileEntity);
    }

    @Override
    public boolean existsById(String profileId) {
        return jpaProfileRepository.existsById(profileId);
    }
}
