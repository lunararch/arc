package be.kdg.ip3.arc.profile.domain;

import be.kdg.ip3.arc.profile.exceptions.DisplayNameTooLongException;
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


    public void updateDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name cannot be empty");
        }
        if (displayName.length() > 50) {
            throw new DisplayNameTooLongException(displayName);
        }
        this.displayName = displayName;
        updatedAt();
    }

    public void updateAvatarUrl(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank()) {
            throw new IllegalArgumentException("Avatar URL cannot be empty");
        }
        this.avatarUrl = avatarUrl;
        updatedAt();
    }

    public void updateBio(String bio) {
        this.bio = bio;
        updatedAt();
    }

    private void updatedAt() {
        this.updatedAt = LocalDateTime.now();
    }
}
