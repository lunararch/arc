package be.kdg.ip3.arc.profile.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfileRepository {
    Profile save(Profile profile);
    
    Optional<Profile> findById(String profileId);
    
    Optional<Profile> findByUsername(String username);
    
    Optional<Profile> findByKeycloakId(String keycloakId);
    
    List<Profile> searchByUsername(String usernamePattern, int limit);
    
    void delete(Profile profile);
    
    boolean existsById(String profileId);
}
