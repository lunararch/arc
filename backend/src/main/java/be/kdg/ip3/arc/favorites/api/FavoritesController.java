package be.kdg.ip3.arc.favorites.api;

import be.kdg.ip3.arc.favorites.api.dto.AddFavoriteRequest;
import be.kdg.ip3.arc.favorites.api.dto.FavoriteGameDto;
import be.kdg.ip3.arc.favorites.api.dto.FavoriteGameIdsResponse;
import be.kdg.ip3.arc.favorites.application.FavoritesService;
import be.kdg.ip3.arc.favorites.exceptions.FavoriteNotFoundException;
import be.kdg.ip3.arc.favorites.exceptions.GameAlreadyFavoritedException;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.exceptions.GameNotFoundException;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
public class FavoritesController {

    private static final Logger log = LoggerFactory.getLogger(FavoritesController.class);

    private final FavoritesService favoritesService;

    public FavoritesController(FavoritesService favoritesService) {
        this.favoritesService = favoritesService;
    }

    @GetMapping
    public ResponseEntity<List<FavoriteGameDto>> getMyFavorites() {
        List<Game> favoriteGames = favoritesService.getMyFavoriteGames();
        List<FavoriteGameDto> dtos = favoriteGames.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/ids")
    public ResponseEntity<FavoriteGameIdsResponse> getMyFavoriteIds() {
        Set<String> favoriteGameIds = favoritesService.getMyFavoriteGameIds();
        return ResponseEntity.ok(new FavoriteGameIdsResponse(favoriteGameIds));
    }

    @GetMapping("/profile/{profileId}")
    public ResponseEntity<List<FavoriteGameDto>> getFavoritesByProfile(@PathVariable String profileId) {
        ProfileId pid = ProfileId.of(profileId);
        List<Game> favoriteGames = favoritesService.getFavoriteGamesByProfileId(pid);
        List<FavoriteGameDto> dtos = favoriteGames.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> addFavorite(@Valid @RequestBody AddFavoriteRequest request) {
        try {
            favoritesService.addFavorite(GameId.of(request.gameId()));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Game added to favorites"));
        } catch (GameAlreadyFavoritedException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (GameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{gameId}")
    public ResponseEntity<?> removeFavorite(@PathVariable String gameId) {
        try {
            favoritesService.removeFavorite(GameId.of(gameId));
            return ResponseEntity.ok(Map.of("message", "Game removed from favorites"));
        } catch (FavoriteNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/check/{gameId}")
    public ResponseEntity<Map<String, Boolean>> checkFavorite(@PathVariable String gameId) {
        boolean isFavorite = favoritesService.isFavorite(GameId.of(gameId));
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }

    private FavoriteGameDto toDto(Game game) {
        return new FavoriteGameDto(
                game.getGameId().id(),
                game.getName(),
                game.getDescription(),
                game.getIconUrl(),
                game.getGameUrl(),
                game.isOnline(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception e) {
        log.error("Error in favorites controller", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An error occurred: " + e.getMessage()));
    }
}
