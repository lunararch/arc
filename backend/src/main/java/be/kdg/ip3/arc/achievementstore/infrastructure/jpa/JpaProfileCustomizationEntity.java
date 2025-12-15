package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import be.kdg.ip3.arc.achievementstore.domain.ProfileCustomization;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "profile_customizations")
@Getter
public class JpaProfileCustomizationEntity {

    @Id
    @Column(name = "profile_id", length = 50)
    private String profileId;

    @Column(name = "active_theme", length = 50)
    private String activeTheme;

    @Column(name = "active_profile_background", length = 50)
    private String activeProfileBackground;

    @Column(name = "active_profile_border", length = 50)
    private String activeProfileBorder;

    @Column(name = "active_avatar_frame", length = 50)
    private String activeAvatarFrame;

    @Column(name = "active_badge", length = 50)
    private String activeBadge;

    @Column(name = "active_title", length = 50)
    private String activeTitle;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected JpaProfileCustomizationEntity() {
    }

    public JpaProfileCustomizationEntity(String profileId, String activeTheme,
                                         String activeProfileBackground, String activeProfileBorder,
                                         String activeAvatarFrame, String activeBadge,
                                         String activeTitle, LocalDateTime updatedAt) {
        this.profileId = profileId;
        this.activeTheme = activeTheme;
        this.activeProfileBackground = activeProfileBackground;
        this.activeProfileBorder = activeProfileBorder;
        this.activeAvatarFrame = activeAvatarFrame;
        this.activeBadge = activeBadge;
        this.activeTitle = activeTitle;
        this.updatedAt = updatedAt;
    }

    public static JpaProfileCustomizationEntity fromDomain(ProfileCustomization customization) {
        return new JpaProfileCustomizationEntity(
                customization.getProfileId().id(),
                customization.getActiveTheme() != null ? customization.getActiveTheme().id() : null,
                customization.getActiveProfileBackground() != null ? customization.getActiveProfileBackground().id() : null,
                customization.getActiveProfileBorder() != null ? customization.getActiveProfileBorder().id() : null,
                customization.getActiveAvatarFrame() != null ? customization.getActiveAvatarFrame().id() : null,
                customization.getActiveBadge() != null ? customization.getActiveBadge().id() : null,
                customization.getActiveTitle() != null ? customization.getActiveTitle().id() : null,
                customization.getUpdatedAt().dateTime()
        );
    }

    public ProfileCustomization toDomain() {
        return ProfileCustomization.reconstruct(
                ProfileId.of(this.profileId),
                this.activeTheme != null ? StoreItemId.of(this.activeTheme) : null,
                this.activeProfileBackground != null ? StoreItemId.of(this.activeProfileBackground) : null,
                this.activeProfileBorder != null ? StoreItemId.of(this.activeProfileBorder) : null,
                this.activeAvatarFrame != null ? StoreItemId.of(this.activeAvatarFrame) : null,
                this.activeBadge != null ? StoreItemId.of(this.activeBadge) : null,
                this.activeTitle != null ? StoreItemId.of(this.activeTitle) : null,
                ArcDateTime.of(this.updatedAt)
        );
    }
}
