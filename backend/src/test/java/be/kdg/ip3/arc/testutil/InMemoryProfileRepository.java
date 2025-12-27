package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryProfileRepository implements ProfileRepository {

    private final Map<String, Profile> profiles = new ConcurrentHashMap<>();

    @Override
    public Profile save(Profile profile) {
        profiles.put(profile.getId().id(), profile);
        return profile;
    }

    @Override
    public Optional<Profile> findById(String profileId) {
        return Optional.ofNullable(profiles.get(profileId));
    }

    @Override
    public Optional<Profile> findByUsername(String username) {
        return profiles.values().stream()
                .filter(p -> p.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Optional<Profile> findByKeycloakId(String keycloakId) {
        return profiles.values().stream()
                .filter(p -> p.getKeycloakId().equals(keycloakId))
                .findFirst();
    }

    @Override
    public List<Profile> searchByUsernameExcludingUser(String usernamePattern, String excludeUsername, int limit) {
        return profiles.values().stream()
                .filter(p -> !p.getUsername().equals(excludeUsername))
                .filter(p -> p.getUsername().toLowerCase().contains(usernamePattern.toLowerCase()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Profile profile) {
        profiles.remove(profile.getId().id());
    }

    public void clear() {
        profiles.clear();
    }

    public int count() {
        return profiles.size();
    }

    public List<Profile> findAll() {
        return new ArrayList<>(profiles.values());
    }
}
