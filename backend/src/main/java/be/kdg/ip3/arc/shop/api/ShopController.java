package be.kdg.ip3.arc.shop.api;

import be.kdg.ip3.arc.gamecatalog.domain.Game;
import be.kdg.ip3.arc.gamecatalog.shared.GameId;
import be.kdg.ip3.arc.lobby.shared.LobbyFacade;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shop.api.dto.*;
import be.kdg.ip3.arc.shop.application.ShopService;
import be.kdg.ip3.arc.shop.domain.GamePurchase;
import be.kdg.ip3.arc.shop.exceptions.GameAlreadyOwnedException;
import be.kdg.ip3.arc.shop.exceptions.PaymentProcessingException;
import be.kdg.ip3.arc.shop.exceptions.StripeConfigurationException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    private static final Logger log = LoggerFactory.getLogger(ShopController.class);

    private final ShopService shopService;
    private final ProfileFacade profileService;
    private final LobbyFacade lobbyFacade;

    public ShopController(ShopService shopService, ProfileFacade profileService, LobbyFacade lobbyFacade) {
        this.shopService = shopService;
        this.profileService = profileService;
        this.lobbyFacade = lobbyFacade;
    }

    @GetMapping("/games")
    public ResponseEntity<List<ShopGameDto>> getShopGames(@AuthenticationPrincipal Jwt jwt) {
        Profile profile = profileService.getProfileById(ProfileId.of(jwt.getClaimAsString("sub")));

        List<Game> games = shopService.getShopGames();
        List<GameId> ownedGameIds = shopService.getOwnedGameIds(profile.getId());
        Set<String> ownedGameIdStrings = ownedGameIds.stream()
                .map(GameId::id)
                .collect(Collectors.toSet());

        List<ShopGameDto> shopGames = new ArrayList<>();
        for (Game game : games) {
            int currentPlayersCount = 0;
            if (game.isOnline()) {
                currentPlayersCount = lobbyFacade.countPlayersInGame(game.getGameId());
            }
            shopGames.add(new ShopGameDto(
                    game.getGameId().id(),
                    game.getName(),
                    game.getDescription(),
                    game.getIconUrl(),
                    game.getPrice(),
                    game.getCurrency(),
                    game.isOnline(),
                    ownedGameIdStrings.contains(game.getGameId().id()),
                    currentPlayersCount
            ));
        }

        return ResponseEntity.ok(shopGames);
    }

    @GetMapping("/library")
    public ResponseEntity<List<LibraryGameDto>> getLibrary(@AuthenticationPrincipal Jwt jwt) {
        Profile profile = profileService.getProfileById(ProfileId.of(jwt.getClaimAsString("sub")));

        List<Game> ownedGames = shopService.getOwnedGames(profile.getId());
        List<GamePurchase> purchases = shopService.getCompletedPurchases(profile.getId());

        Map<String, GamePurchase> purchaseMap = new HashMap<>();
        for (GamePurchase purchase : purchases) {
            purchaseMap.put(purchase.getGameId().id(), purchase);
        }

        List<LibraryGameDto> libraryGames = new ArrayList<>();
        for (Game game : ownedGames) {
            GamePurchase purchase = purchaseMap.get(game.getGameId().id());
            int currentPlayersCount = 0;
            if (game.isOnline()) {
                currentPlayersCount = lobbyFacade.countPlayersInGame(game.getGameId());
            }
            libraryGames.add(new LibraryGameDto(
                    game.getGameId().id(),
                    game.getName(),
                    game.getDescription(),
                    game.getIconUrl(),
                    game.getGameUrl(),
                    game.isOnline(),
                    purchase != null && purchase.getCompletedAt() != null
                            ? purchase.getCompletedAt().toString()
                            : null,
                    currentPlayersCount
            ));
        }

        return ResponseEntity.ok(libraryGames);
    }

    @GetMapping("/ownership/{gameId}")
    public ResponseEntity<OwnershipCheckResponse> checkOwnership(
            @PathVariable String gameId,
            @AuthenticationPrincipal Jwt jwt) {
        Profile profile = profileService.getProfileById(ProfileId.of(jwt.getClaimAsString("sub")));
        boolean owned = shopService.ownsGame(profile.getId(), GameId.of(gameId));
        return ResponseEntity.ok(new OwnershipCheckResponse(gameId, owned));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> createCheckout(
            @Valid @RequestBody CreateCheckoutRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            Profile profile = profileService.getProfileById(ProfileId.of(jwt.getClaimAsString("sub")));
            String checkoutUrl = shopService.createCheckoutSession(
                    profile.getId(),
                    GameId.of(request.gameId())
            );

            log.info("Created checkout for game {} by user {}",
                    request.gameId(), profile.getUsername());

            return ResponseEntity.ok(new CheckoutResponse(checkoutUrl, null));

        } catch (GameAlreadyOwnedException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (StripeConfigurationException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Payment processing is not available"));
        } catch (PaymentProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/verify-session")
    public ResponseEntity<Map<String, Object>> verifySession(
            @RequestParam String sessionId) {
        boolean success = shopService.verifyCheckoutSession(sessionId);

        return ResponseEntity.ok(Map.of(
                "success", success,
                "sessionId", sessionId
        ));
    }

    @GetMapping("/purchases")
    public ResponseEntity<List<PurchaseDto>> getPurchaseHistory(@AuthenticationPrincipal Jwt jwt) {
        Profile profile = profileService.getProfileById(ProfileId.of(jwt.getClaimAsString("sub")));
        List<PurchaseDto> purchases = shopService.getPurchaseHistoryWithGameNames(profile.getId());
        return ResponseEntity.ok(purchases);
    }
}
