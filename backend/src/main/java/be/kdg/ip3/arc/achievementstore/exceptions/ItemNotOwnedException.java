package be.kdg.ip3.arc.achievementstore.exceptions;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

public class ItemNotOwnedException extends RuntimeException {

    private final StoreItemId itemId;
    private final ProfileId profileId;

    public ItemNotOwnedException(StoreItemId itemId, ProfileId profileId) {
        super("Item " + itemId + " is not owned by profile " + profileId);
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
