package be.kdg.ip3.arc.favorites.infrastructure.jpa;

import be.kdg.ip3.arc.favorites.domain.FavoriteGame;
import be.kdg.ip3.arc.favorites.shared.FavoriteId;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "favorite_games",
        uniqueConstraints = @UniqueConstraint(columnNames = {"profile_id", "game_id"}),
        indexes = {
                @Index(name = "idx_favorite_profile_id", columnList = "profile_id"),
                @Index(name = "idx_favorite_game_id", columnList = "game_id")
        })
@Getter
public class JpaFavoriteGameEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "profile_id", nullable = false, length = 50)
    private String profileId;

    @Column(name = "game_id", nullable = false, length = 50)
    private String gameId;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;

    protected JpaFavoriteGameEntity() {
    } // for JPA

    public JpaFavoriteGameEntity(String id, String profileId, String gameId, LocalDateTime addedAt) {
        this.id = id;
        this.profileId = profileId;
        this.gameId = gameId;
        this.addedAt = addedAt;
    }

    public static JpaFavoriteGameEntity fromDomain(FavoriteGame favoriteGame) {
        return new JpaFavoriteGameEntity(
                favoriteGame.getId().id(),
                favoriteGame.getProfileId().id(),
                favoriteGame.getGameId().id(),
                favoriteGame.getAddedAt().dateTime()
        );
    }

    public FavoriteGame toDomain() {
        return FavoriteGame.reconstruct(
                FavoriteId.of(this.id),
                ProfileId.of(this.profileId),
                GameId.of(this.gameId),
                ArcDateTime.of(this.addedAt)
        );
    }
}
