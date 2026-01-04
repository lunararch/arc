package be.kdg.ip3.arc.achievementstore.exceptions;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class StoreItemNotFoundException extends NotFoundException {

    private final StoreItemId itemId;

    public StoreItemNotFoundException(StoreItemId itemId) {
        super("Store item not found: " + itemId);
        this.itemId = itemId;
    }

    public StoreItemId getItemId() {
        return itemId;
    }
}
