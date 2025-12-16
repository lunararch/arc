package be.kdg.ip3.arc.profile.infrastructure.jpa;

import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "profiles")
public class JpaProfileEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "keycloak_id", unique = true, nullable = false)
    private String keycloakId;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String email;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "bio_public", nullable = false)
    private boolean bioPublic = true;

    @Column(name = "statistics_public", nullable = false)
    private boolean statisticsPublic = true;

    @Column(name = "achievements_public", nullable = false)
    private boolean achievementsPublic = true;

    protected JpaProfileEntity() {
    } // for JPA

    public JpaProfileEntity(String id, String keycloakId, String username, String email,
                            String displayName, String firstName, String lastName,
                            String avatarUrl, String bio, LocalDateTime createdAt, LocalDateTime updatedAt,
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

    public static JpaProfileEntity fromDomain(Profile profile) {
        return new JpaProfileEntity(
                profile.getId().id(),
                profile.getKeycloakId(),
                profile.getUsername(),
                profile.getEmail(),
                profile.getDisplayName(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getAvatarUrl(),
                profile.getBio(),
                profile.getCreatedAt().dateTime(),
                profile.getUpdatedAt().dateTime(),
                profile.isBioPublic(),
                profile.isStatisticsPublic(),
                profile.isAchievementsPublic()
        );
    }

    public Profile toDomain() {
        return Profile.reconstruct(
                new ProfileId(this.id),
                this.keycloakId,
                this.username,
                this.email,
                this.displayName,
                this.firstName,
                this.lastName,
                this.avatarUrl,
                this.bio,
                ArcDateTime.of(this.createdAt),
                ArcDateTime.of(this.updatedAt),
                this.bioPublic,
                this.statisticsPublic,
                this.achievementsPublic
        );
    }
}
