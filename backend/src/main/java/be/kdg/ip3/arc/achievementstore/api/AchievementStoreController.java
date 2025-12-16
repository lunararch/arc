package be.kdg.ip3.arc.achievementstore.api;

import be.kdg.ip3.arc.achievementstore.api.dto.*;
import be.kdg.ip3.arc.achievementstore.application.AchievementStoreService;
import be.kdg.ip3.arc.achievementstore.domain.*;
import be.kdg.ip3.arc.achievementstore.exceptions.InsufficientCreditsException;
import be.kdg.ip3.arc.achievementstore.exceptions.ItemAlreadyOwnedException;
import be.kdg.ip3.arc.achievementstore.exceptions.ItemNotOwnedException;
import be.kdg.ip3.arc.achievementstore.exceptions.StoreItemNotFoundException;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/achievement-store")
public class AchievementStoreController {

    private static final Logger log = LoggerFactory.getLogger(AchievementStoreController.class);

    private final AchievementStoreService storeService;
    private final ProfileService profileService;

    public AchievementStoreController(AchievementStoreService storeService,
                                      ProfileService profileService) {
        this.storeService = storeService;
        this.profileService = profileService;
    }

    @GetMapping("/items")
    public ResponseEntity<List<StoreItemDto>> getAllItems(@AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        List<StoreItem> items = storeService.getAllActiveItems();
        Set<StoreItemId> ownedIds = getOwnedItemIds(profileId);
        ProfileCustomization customization = storeService.getOrCreateCustomization(profileId);

        List<StoreItemDto> dtos = items.stream()
                .map(item -> {
                    boolean owned = ownedIds.contains(item.getId());
                    boolean equipped = isEquipped(customization, item.getId(), item.getCategory());
                    return StoreItemDto.from(item, owned, equipped);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/items/category/{category}")
    public ResponseEntity<List<StoreItemDto>> getItemsByCategory(
            @PathVariable String category,
            @AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        StoreItemCategory cat = StoreItemCategory.valueOf(category.toUpperCase());
        List<StoreItem> items = storeService.getItemsByCategory(cat);
        Set<StoreItemId> ownedIds = getOwnedItemIds(profileId);
        ProfileCustomization customization = storeService.getOrCreateCustomization(profileId);

        List<StoreItemDto> dtos = items.stream()
                .map(item -> {
                    boolean owned = ownedIds.contains(item.getId());
                    boolean equipped = isEquipped(customization, item.getId(), item.getCategory());
                    return StoreItemDto.from(item, owned, equipped);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/items/{itemId}")
    public ResponseEntity<StoreItemDto> getItem(
            @PathVariable String itemId,
            @AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        StoreItem item = storeService.getItem(StoreItemId.of(itemId));
        boolean owned = storeService.ownsItem(profileId, StoreItemId.of(itemId));
        ProfileCustomization customization = storeService.getOrCreateCustomization(profileId);
        boolean equipped = isEquipped(customization, item.getId(), item.getCategory());

        return ResponseEntity.ok(StoreItemDto.from(item, owned, equipped));
    }

    @PostMapping("/items")
    public ResponseEntity<StoreItemDto> createItem(@RequestBody CreateStoreItemRequest request) {
        StoreItem item = storeService.createItem(
                request.name(),
                request.description(),
                request.category(),
                request.price(),
                request.assetUrl(),
                request.previewUrl(),
                request.cssValue(),
                request.sortOrder()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(StoreItemDto.from(item));
    }

    @GetMapping("/wallet")
    public ResponseEntity<WalletDto> getWallet(@AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        ProfileWallet wallet = storeService.getOrCreateWallet(profileId);
        return ResponseEntity.ok(WalletDto.from(wallet));
    }

    @GetMapping("/wallet/balance")
    public ResponseEntity<Map<String, Integer>> getBalance(@AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        int balance = storeService.getBalance(profileId);
        return ResponseEntity.ok(Map.of("balance", balance));
    }

    @PostMapping("/purchase")
    public ResponseEntity<?> purchaseItem(
            @RequestBody PurchaseRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);

        try {
            StorePurchase purchase = storeService.purchaseItem(profileId, StoreItemId.of(request.itemId()));
            StoreItem item = storeService.getItem(StoreItemId.of(request.itemId()));
            ProfileWallet wallet = storeService.getOrCreateWallet(profileId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "purchaseId", purchase.getId().id(),
                    "itemName", item.getName(),
                    "pricePaid", purchase.getPricePaid(),
                    "newBalance", wallet.getBalance()
            ));
        } catch (InsufficientCreditsException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "error", "INSUFFICIENT_CREDITS",
                    "message", e.getMessage(),
                    "balance", e.getBalance(),
                    "required", e.getRequired()
            ));
        } catch (ItemAlreadyOwnedException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "error", "ALREADY_OWNED",
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/purchases")
    public ResponseEntity<List<StorePurchaseDto>> getPurchaseHistory(@AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        List<StorePurchase> purchases = storeService.getPurchaseHistory(profileId);

        List<StorePurchaseDto> dtos = purchases.stream()
                .map(purchase -> {
                    StoreItem item = storeService.getItem(purchase.getItemId());
                    return StorePurchaseDto.from(purchase, item.getName(), item.getCategory().name());
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/owned")
    public ResponseEntity<List<StoreItemDto>> getOwnedItems(@AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        List<StoreItem> items = storeService.getOwnedItems(profileId);
        ProfileCustomization customization = storeService.getOrCreateCustomization(profileId);

        List<StoreItemDto> dtos = items.stream()
                .map(item -> {
                    boolean equipped = isEquipped(customization, item.getId(), item.getCategory());
                    return StoreItemDto.from(item, true, equipped);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/customization")
    public ResponseEntity<ProfileCustomizationDto> getCustomization(@AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        ProfileCustomization customization = storeService.getOrCreateCustomization(profileId);

        StoreItemDto themeItem = resolveItem(customization.getActiveTheme());
        StoreItemDto backgroundItem = resolveItem(customization.getActiveProfileBackground());
        StoreItemDto borderItem = resolveItem(customization.getActiveProfileBorder());
        StoreItemDto frameItem = resolveItem(customization.getActiveAvatarFrame());
        StoreItemDto badgeItem = resolveItem(customization.getActiveBadge());
        StoreItemDto titleItem = resolveItem(customization.getActiveTitle());

        return ResponseEntity.ok(ProfileCustomizationDto.from(
                customization, themeItem, backgroundItem, borderItem, frameItem, badgeItem, titleItem
        ));
    }

    @GetMapping("/customization/{profileId}")
    public ResponseEntity<ProfileCustomizationDto> getProfileCustomization(@PathVariable String profileId) {
        Profile profile = profileService.getProfileById(ProfileId.of(profileId));
        ProfileCustomization customization = storeService.getOrCreateCustomization(profile.getId());

        StoreItemDto themeItem = resolveItem(customization.getActiveTheme());
        StoreItemDto backgroundItem = resolveItem(customization.getActiveProfileBackground());
        StoreItemDto borderItem = resolveItem(customization.getActiveProfileBorder());
        StoreItemDto frameItem = resolveItem(customization.getActiveAvatarFrame());
        StoreItemDto badgeItem = resolveItem(customization.getActiveBadge());
        StoreItemDto titleItem = resolveItem(customization.getActiveTitle());

        return ResponseEntity.ok(ProfileCustomizationDto.from(
                customization, themeItem, backgroundItem, borderItem, frameItem, badgeItem, titleItem
        ));
    }

    @PostMapping("/equip")
    public ResponseEntity<?> equipItem(
            @RequestBody EquipRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);

        try {
            ProfileCustomization customization = storeService.equipItem(profileId, StoreItemId.of(request.itemId()));
            return ResponseEntity.ok(ProfileCustomizationDto.from(customization));
        } catch (ItemNotOwnedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "error", "NOT_OWNED",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/unequip")
    public ResponseEntity<ProfileCustomizationDto> unequipItem(
            @RequestBody UnequipRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        StoreItemCategory category = StoreItemCategory.valueOf(request.category().toUpperCase());
        ProfileCustomization customization = storeService.unequipItem(profileId, category);
        return ResponseEntity.ok(ProfileCustomizationDto.from(customization));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<CreditTransactionDto>> getTransactions(
            @RequestParam(defaultValue = "50") int limit,
            @AuthenticationPrincipal Jwt jwt) {
        ProfileId profileId = getProfileId(jwt);
        List<CreditTransaction> transactions = storeService.getTransactionHistory(profileId, limit);

        List<CreditTransactionDto> dtos = transactions.stream()
                .map(CreditTransactionDto::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        List<String> categories = Stream.of(StoreItemCategory.values())
                .map(Enum::name)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categories);
    }

    @PostMapping("/admin/grant-credits")
    public ResponseEntity<WalletDto> grantCredits(
            @RequestParam(required = false) String playerId,
            @RequestParam int amount,
            @RequestParam(defaultValue = "Admin testing grant") String reason,
            @AuthenticationPrincipal Jwt jwt) {

        ProfileId targetProfileId = playerId != null
                ? ProfileId.of(playerId)
                : getProfileId(jwt);

        storeService.grantCredits(targetProfileId, amount, reason);
        ProfileWallet wallet = storeService.getWallet(targetProfileId);

        log.info("Admin granted {} credits to profile {} - Reason: {}", amount, targetProfileId.id(), reason);

        return ResponseEntity.ok(WalletDto.from(wallet));
    }

    private ProfileId getProfileId(Jwt jwt) {
        return profileService.getProfileById(ProfileId.of(jwt.getClaimAsString("sub"))).getId();
    }

    private Set<StoreItemId> getOwnedItemIds(ProfileId profileId) {
        return storeService.getOwnedItems(profileId).stream()
                .map(StoreItem::getId)
                .collect(Collectors.toSet());
    }

    private boolean isEquipped(ProfileCustomization customization, StoreItemId itemId, StoreItemCategory category) {
        StoreItemId equippedId = customization.getActiveItem(category);
        return equippedId != null && equippedId.id().equals(itemId.id());
    }

    private StoreItemDto resolveItem(StoreItemId itemId) {
        if (itemId == null) return null;
        try {
            StoreItem item = storeService.getItem(itemId);
            return StoreItemDto.from(item, true, true);
        } catch (StoreItemNotFoundException e) {
            return null;
        }
    }
}
