package be.kdg.ip3.arc.favorites.application;

import be.kdg.ip3.arc.favorites.domain.FavoriteGame;
import be.kdg.ip3.arc.favorites.domain.FavoriteGameRepository;
import be.kdg.ip3.arc.favorites.exceptions.FavoriteNotFoundException;
import be.kdg.ip3.arc.favorites.exceptions.GameAlreadyFavoritedException;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.domain.GameRepository;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class FavoritesService {

    private static final Logger log = LoggerFactory.getLogger(FavoritesService.class);
    private static final int MAX_FAVORITES = 10;

    private final FavoriteGameRepository favoriteGameRepository;
    private final GameRepository gameRepository;
    private final ProfileFacade profileFacade;

    public FavoritesService(FavoriteGameRepository favoriteGameRepository,
                            GameRepository gameRepository,
                            ProfileFacade profileFacade) {
        this.favoriteGameRepository = favoriteGameRepository;
        this.gameRepository = gameRepository;
        this.profileFacade = profileFacade;
    }

    public FavoriteGame addFavorite(GameId gameId) {
        Profile currentProfile = getCurrentProfile();
        ProfileId profileId = currentProfile.getId();

        if (gameRepository.findById(gameId).isEmpty()) {
            throw new GameNotFoundException("Game not found: " + gameId.id());
        }

        if (favoriteGameRepository.existsByProfileIdAndGameId(profileId, gameId)) {
            throw new GameAlreadyFavoritedException("Game is already in favorites");
        }

        int currentCount = favoriteGameRepository.countByProfileId(profileId);
        if (currentCount >= MAX_FAVORITES) {
            throw new IllegalStateException("Maximum number of favorites (" + MAX_FAVORITES + ") reached");
        }

        FavoriteGame favorite = FavoriteGame.create(profileId, gameId);
        FavoriteGame saved = favoriteGameRepository.save(favorite);

        log.info("User {} added game {} to favorites", currentProfile.getUsername(), gameId.id());
        return saved;
    }

    public void removeFavorite(GameId gameId) {
        Profile currentProfile = getCurrentProfile();
        ProfileId profileId = currentProfile.getId();

        if (!favoriteGameRepository.existsByProfileIdAndGameId(profileId, gameId)) {
            throw new FavoriteNotFoundException("Game is not in favorites");
        }

        favoriteGameRepository.deleteByProfileIdAndGameId(profileId, gameId);
        log.info("User {} removed game {} from favorites", currentProfile.getUsername(), gameId.id());
    }

    @Transactional(readOnly = true)
    public List<Game> getMyFavoriteGames() {
        Profile currentProfile = getCurrentProfile();
        return getFavoriteGamesByProfileId(currentProfile.getId());
    }

    @Transactional(readOnly = true)
    public Set<String> getMyFavoriteGameIds() {
        Profile currentProfile = getCurrentProfile();
        return favoriteGameRepository.findFavoriteGameIdsByProfileId(currentProfile.getId())
                .stream()
                .map(GameId::id)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public List<Game> getFavoriteGamesByProfileId(ProfileId profileId) {
        List<GameId> favoriteGameIds = favoriteGameRepository.findFavoriteGameIdsByProfileId(profileId);

        if (favoriteGameIds.isEmpty()) {
            return List.of();
        }

        return gameRepository.findAllByIds(favoriteGameIds);
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(GameId gameId) {
        Profile currentProfile = getCurrentProfile();
        return favoriteGameRepository.existsByProfileIdAndGameId(currentProfile.getId(), gameId);
    }

    private Profile getCurrentProfile() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String keycloakId = jwt.getClaimAsString("sub");
        return profileFacade.getProfileById(ProfileId.of(keycloakId));
    }
}
