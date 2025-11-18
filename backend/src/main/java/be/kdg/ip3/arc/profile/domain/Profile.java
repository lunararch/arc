package be.kdg.ip3.arc.profile.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

@Getter
@AggregateRoot
public class Profile {
    private ProfileId id;
    private String keycloakId;
    private String username;
    private String email;
    private String displayName;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String bio;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Profile() {
    }

    public Profile(ProfileId id, String keycloakId, String username, String email,
                   String displayName, String firstName, String lastName,
                   String avatarUrl, String bio, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.keycloakId = keycloakId;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Profile reconstruct(ProfileId id, String keycloakId, String username, String email,
                                       String displayName, String firstName, String lastName,
                                       String avatarUrl, String bio, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Profile(id, keycloakId, username, email, displayName, firstName, lastName,
                avatarUrl, bio, createdAt, updatedAt);
    }


    public void placeDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void placeAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void placeBio(String bio) {
        this.bio = bio;
    }

    public void updatedAt() {
        this.updatedAt = LocalDateTime.now();
    }
}
