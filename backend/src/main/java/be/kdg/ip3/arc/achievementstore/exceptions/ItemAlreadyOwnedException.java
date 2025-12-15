package be.kdg.ip3.arc.achievementstore.exceptions;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

public class ItemAlreadyOwnedException extends RuntimeException {

    private final StoreItemId itemId;
    private final ProfileId profileId;

    public ItemAlreadyOwnedException(StoreItemId itemId, ProfileId profileId) {
        super("Item " + itemId + " is already owned by profile " + profileId);
        this.itemId = itemId;
        this.profileId = profileId;
    }

    public StoreItemId getItemId() {
        return itemId;
    }

    public ProfileId getProfileId() {
        return profileId;
    }
}
