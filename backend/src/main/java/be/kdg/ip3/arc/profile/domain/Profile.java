package be.kdg.ip3.arc.profile.domain;

import be.kdg.ip3.arc.profile.exceptions.DisplayNameTooLongException;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

@Getter
@AggregateRoot
public class Profile {

    private static final int MAX_DISPLAY_NAME_LENGTH = 50;
    private static final int MAX_BIO_LENGTH = 500;
    
    private final ProfileId id;
    private final String keycloakId;
    private final String username;
    private final String email;
    private String displayName;
    private final String firstName;
    private final String lastName;
    private String avatarUrl;
    private String bio;
    private final ArcDateTime createdAt;
    private ArcDateTime updatedAt;

    private boolean bioPublic;
    private boolean statisticsPublic;
    private boolean achievementsPublic;

    public Profile(String keycloakId, String username, String email,
                   String displayName, String firstName, String lastName,
                   String avatarUrl, String bio, ArcDateTime createdAt, ArcDateTime updatedAt) {
        this.id = ProfileId.generate();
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
        this.bioPublic = true;
        this.statisticsPublic = true;
        this.achievementsPublic = true;
    }

    private Profile(ProfileId id, String keycloakId, String username, String email,
                    String displayName, String firstName, String lastName,
                    String avatarUrl, String bio, ArcDateTime createdAt, ArcDateTime updatedAt,
                    boolean bioPublic, boolean statisticsPublic, boolean achievementsPublic) {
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
        this.bioPublic = bioPublic;
        this.statisticsPublic = statisticsPublic;
        this.achievementsPublic = achievementsPublic;
    }

    public static Profile reconstruct(ProfileId id, String keycloakId, String username, String email,
                                       String displayName, String firstName, String lastName,
                                      String avatarUrl, String bio, ArcDateTime createdAt, ArcDateTime updatedAt,
                                      boolean bioPublic, boolean statisticsPublic, boolean achievementsPublic) {
        return new Profile(id, keycloakId, username, email, displayName, firstName, lastName,
                avatarUrl, bio, createdAt, updatedAt,
                bioPublic, statisticsPublic, achievementsPublic);
    }

    private static boolean isValidUrl(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    public void updateDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name cannot be empty");
        }
        String trimmed = displayName.trim();
        if (trimmed.length() > MAX_DISPLAY_NAME_LENGTH) {
            throw new DisplayNameTooLongException(displayName);
        }
        this.displayName = trimmed;
        updatedAt();
    }

    public void updateAvatarUrl(String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank()) {
            throw new IllegalArgumentException("Avatar URL cannot be empty");
        }
        if (!isValidUrl(avatarUrl)) {
            throw new IllegalArgumentException("Avatar URL must be a valid URL (http:// or https://)");
        }
        this.avatarUrl = avatarUrl.trim();
        updatedAt();
    }

    public void updateBio(String bio) {
        if (bio != null && bio.length() > MAX_BIO_LENGTH) {
            throw new IllegalArgumentException("Bio cannot exceed " + MAX_BIO_LENGTH + " characters");
        }
        this.bio = bio != null ? bio.trim() : null;
        updatedAt();
    }

    private void updatedAt() {
        this.updatedAt = ArcDateTime.now();
    }

    public void clearAvatarUrl() {
        this.avatarUrl = null;
        updatedAt();
    }


    public void makeBioPublic(boolean bioPublic) {
        this.bioPublic = bioPublic;
        updatedAt();
    }

    public void makeStatisticsPublic(boolean statisticsPublic) {
        this.statisticsPublic = statisticsPublic;
        updatedAt();
    }

    public void makeAchievementsPublic(boolean achievementsPublic) {
        this.achievementsPublic = achievementsPublic;
        updatedAt();
    }
}
