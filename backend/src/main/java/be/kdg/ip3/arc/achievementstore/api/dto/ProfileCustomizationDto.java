package be.kdg.ip3.arc.achievementstore.api.dto;

import be.kdg.ip3.arc.achievementstore.domain.ProfileCustomization;

public record ProfileCustomizationDto(
        String profileId,
        String activeTheme,
        String activeProfileBackground,
        String activeProfileBorder,
        String activeAvatarFrame,
        String activeBadge,
        String activeTitle,
        StoreItemDto themeItem,
        StoreItemDto backgroundItem,
        StoreItemDto borderItem,
        StoreItemDto frameItem,
        StoreItemDto badgeItem,
        StoreItemDto titleItem
) {
    public static ProfileCustomizationDto from(ProfileCustomization customization) {
        return new ProfileCustomizationDto(
                customization.getProfileId().id(),
                customization.getActiveTheme() != null ? customization.getActiveTheme().id() : null,
                customization.getActiveProfileBackground() != null ? customization.getActiveProfileBackground().id() : null,
                customization.getActiveProfileBorder() != null ? customization.getActiveProfileBorder().id() : null,
                customization.getActiveAvatarFrame() != null ? customization.getActiveAvatarFrame().id() : null,
                customization.getActiveBadge() != null ? customization.getActiveBadge().id() : null,
                customization.getActiveTitle() != null ? customization.getActiveTitle().id() : null,
                null, null, null, null, null, null
        );
    }

    public static ProfileCustomizationDto from(ProfileCustomization customization,
                                               StoreItemDto themeItem,
                                               StoreItemDto backgroundItem,
                                               StoreItemDto borderItem,
                                               StoreItemDto frameItem,
                                               StoreItemDto badgeItem,
                                               StoreItemDto titleItem) {
        return new ProfileCustomizationDto(
                customization.getProfileId().id(),
                customization.getActiveTheme() != null ? customization.getActiveTheme().id() : null,
                customization.getActiveProfileBackground() != null ? customization.getActiveProfileBackground().id() : null,
                customization.getActiveProfileBorder() != null ? customization.getActiveProfileBorder().id() : null,
                customization.getActiveAvatarFrame() != null ? customization.getActiveAvatarFrame().id() : null,
                customization.getActiveBadge() != null ? customization.getActiveBadge().id() : null,
                customization.getActiveTitle() != null ? customization.getActiveTitle().id() : null,
                themeItem, backgroundItem, borderItem, frameItem, badgeItem, titleItem
        );
    }
}
