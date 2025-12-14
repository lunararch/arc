package be.kdg.ip3.arc.shop.exceptions;

import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

public class GameAlreadyOwnedException extends RuntimeException {
    public GameAlreadyOwnedException(GameId gameId, ProfileId profileId) {
        super("Game " + gameId + " is already owned by profile " + profileId);
    }
}
