package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.Objects;


@Getter
@AggregateRoot
public class ProfileCustomization {

    private final ProfileId profileId;
    private StoreItemId activeTheme;
    private StoreItemId activeProfileBackground;
    private StoreItemId activeProfileBorder;
    private StoreItemId activeAvatarFrame;
    private StoreItemId activeBadge;
    private StoreItemId activeTitle;
    private ArcDateTime updatedAt;

    public ProfileCustomization(ProfileId profileId) {
        if (profileId == null) {
            throw new IllegalArgumentException("ProfileId cannot be null");
        }

        this.profileId = profileId;
        this.updatedAt = ArcDateTime.now();
    }

    private ProfileCustomization(ProfileId profileId, StoreItemId activeTheme,
                                 StoreItemId activeProfileBackground, StoreItemId activeProfileBorder,
                                 StoreItemId activeAvatarFrame, StoreItemId activeBadge,
                                 StoreItemId activeTitle, ArcDateTime updatedAt) {
        this.profileId = profileId;
        this.activeTheme = activeTheme;
        this.activeProfileBackground = activeProfileBackground;
        this.activeProfileBorder = activeProfileBorder;
        this.activeAvatarFrame = activeAvatarFrame;
        this.activeBadge = activeBadge;
        this.activeTitle = activeTitle;
        this.updatedAt = updatedAt;
    }

    public static ProfileCustomization reconstruct(ProfileId profileId, StoreItemId activeTheme,
                                                   StoreItemId activeProfileBackground,
                                                   StoreItemId activeProfileBorder,
                                                   StoreItemId activeAvatarFrame,
                                                   StoreItemId activeBadge, StoreItemId activeTitle,
                                                   ArcDateTime updatedAt) {
        return new ProfileCustomization(profileId, activeTheme, activeProfileBackground,
                activeProfileBorder, activeAvatarFrame, activeBadge,
                activeTitle, updatedAt);
    }

    public void equipItem(StoreItemCategory category, StoreItemId itemId) {
        switch (category) {
            case THEME -> this.activeTheme = itemId;
            case PROFILE_BACKGROUND -> this.activeProfileBackground = itemId;
            case PROFILE_BORDER -> this.activeProfileBorder = itemId;
            case AVATAR_FRAME -> this.activeAvatarFrame = itemId;
            case BADGE -> this.activeBadge = itemId;
            case TITLE -> this.activeTitle = itemId;
        }
        this.updatedAt = ArcDateTime.now();
    }

    public void unequipItem(StoreItemCategory category) {
        switch (category) {
            case THEME -> this.activeTheme = null;
            case PROFILE_BACKGROUND -> this.activeProfileBackground = null;
            case PROFILE_BORDER -> this.activeProfileBorder = null;
            case AVATAR_FRAME -> this.activeAvatarFrame = null;
            case BADGE -> this.activeBadge = null;
            case TITLE -> this.activeTitle = null;
        }
        this.updatedAt = ArcDateTime.now();
    }

    public StoreItemId getActiveItem(StoreItemCategory category) {
        return switch (category) {
            case THEME -> activeTheme;
            case PROFILE_BACKGROUND -> activeProfileBackground;
            case PROFILE_BORDER -> activeProfileBorder;
            case AVATAR_FRAME -> activeAvatarFrame;
            case BADGE -> activeBadge;
            case TITLE -> activeTitle;
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProfileCustomization that = (ProfileCustomization) o;
        return Objects.equals(profileId, that.profileId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(profileId);
    }

    @Override
    public String toString() {
        return "ProfileCustomization{" +
                "profileId=" + profileId +
                ", activeTheme=" + activeTheme +
                ", activeProfileBackground=" + activeProfileBackground +
                ", activeProfileBorder=" + activeProfileBorder +
                '}';
    }
}
