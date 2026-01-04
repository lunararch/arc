package be.kdg.ip3.arc.achievementstore.exceptions;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.exception.BadRequestException;

public class ItemNotOwnedException extends BadRequestException {

    private final StoreItemId itemId;
    private final ProfileId profileId;

    public ItemNotOwnedException(StoreItemId itemId, ProfileId profileId) {
        super("Item " + itemId + " is not owned by profile " + profileId, "ITEM_NOT_OWNED");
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
