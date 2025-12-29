package be.kdg.ip3.arc.favorites.domain;

import be.kdg.ip3.arc.favorites.shared.FavoriteId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

@Getter
@AggregateRoot
public class FavoriteGame {

    private final FavoriteId id;
    private final ProfileId profileId;
    private final GameId gameId;
    private final ArcDateTime addedAt;

    private FavoriteGame(FavoriteId id, ProfileId profileId, GameId gameId, ArcDateTime addedAt) {
        this.id = id;
        this.profileId = profileId;
        this.gameId = gameId;
        this.addedAt = addedAt;
    }

    public static FavoriteGame create(ProfileId profileId, GameId gameId) {
        if (profileId == null) {
            throw new IllegalArgumentException("Profile ID cannot be null");
        }
        if (gameId == null) {
            throw new IllegalArgumentException("Game ID cannot be null");
        }

        return new FavoriteGame(
                FavoriteId.generate(),
                profileId,
                gameId,
                ArcDateTime.now()
        );
    }

    public static FavoriteGame reconstruct(FavoriteId id, ProfileId profileId, GameId gameId, ArcDateTime addedAt) {
        return new FavoriteGame(id, profileId, gameId, addedAt);
    }
}
