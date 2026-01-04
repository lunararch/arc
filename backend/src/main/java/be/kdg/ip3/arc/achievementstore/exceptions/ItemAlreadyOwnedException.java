package be.kdg.ip3.arc.achievementstore.exceptions;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.exception.ConflictException;

public class ItemAlreadyOwnedException extends ConflictException {

    private final StoreItemId itemId;
    private final ProfileId profileId;

    public ItemAlreadyOwnedException(StoreItemId itemId, ProfileId profileId) {
        super("Item " + itemId + " is already owned by profile " + profileId, "ITEM_ALREADY_OWNED");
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
