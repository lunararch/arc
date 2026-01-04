package be.kdg.ip3.arc.favorites.api;

import be.kdg.ip3.arc.favorites.api.dto.AddFavoriteRequest;
import be.kdg.ip3.arc.favorites.api.dto.FavoriteGameDto;
import be.kdg.ip3.arc.favorites.api.dto.FavoriteGameIdsResponse;
import be.kdg.ip3.arc.favorites.application.FavoritesService;
import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import jakarta.validation.Valid;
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
    public ResponseEntity<Map<String, String>> addFavorite(@Valid @RequestBody AddFavoriteRequest request) {
        favoritesService.addFavorite(GameId.of(request.gameId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Game added to favorites"));
    }

    @DeleteMapping("/{gameId}")
    public ResponseEntity<Map<String, String>> removeFavorite(@PathVariable String gameId) {
        favoritesService.removeFavorite(GameId.of(gameId));
        return ResponseEntity.ok(Map.of("message", "Game removed from favorites"));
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
}
