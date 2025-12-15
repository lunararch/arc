package be.kdg.ip3.arc.achievementstore.application;

import be.kdg.ip3.arc.achievementstore.domain.*;
import be.kdg.ip3.arc.achievementstore.exceptions.InsufficientCreditsException;
import be.kdg.ip3.arc.achievementstore.exceptions.ItemAlreadyOwnedException;
import be.kdg.ip3.arc.achievementstore.exceptions.ItemNotOwnedException;
import be.kdg.ip3.arc.achievementstore.exceptions.StoreItemNotFoundException;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AchievementStoreService {

    private static final Logger log = LoggerFactory.getLogger(AchievementStoreService.class);

    private final StoreItemRepository storeItemRepository;
    private final ProfileWalletRepository walletRepository;
    private final StorePurchaseRepository purchaseRepository;
    private final CreditTransactionRepository transactionRepository;
    private final ProfileCustomizationRepository customizationRepository;

    public AchievementStoreService(StoreItemRepository storeItemRepository,
                                   ProfileWalletRepository walletRepository,
                                   StorePurchaseRepository purchaseRepository,
                                   CreditTransactionRepository transactionRepository,
                                   ProfileCustomizationRepository customizationRepository) {
        this.storeItemRepository = storeItemRepository;
        this.walletRepository = walletRepository;
        this.purchaseRepository = purchaseRepository;
        this.transactionRepository = transactionRepository;
        this.customizationRepository = customizationRepository;
    }

    public List<StoreItem> getAllActiveItems() {
        return storeItemRepository.findAllActive();
    }

    public List<StoreItem> getItemsByCategory(StoreItemCategory category) {
        return storeItemRepository.findActiveByCategoryOrderBySortOrder(category);
    }

    public StoreItem getItem(StoreItemId itemId) {
        return storeItemRepository.findById(itemId)
                .orElseThrow(() -> new StoreItemNotFoundException(itemId));
    }

    public StoreItem createItem(String name, String description, StoreItemCategory category,
                                int price, String assetUrl, String previewUrl, String cssValue, int sortOrder) {
        StoreItem item = new StoreItem(name, description, category, price, assetUrl, previewUrl, cssValue, sortOrder);
        StoreItem saved = storeItemRepository.save(item);
        log.info("Created store item: {} ({})", saved.getName(), saved.getId().id());
        return saved;
    }

    public ProfileWallet getOrCreateWallet(ProfileId profileId) {
        return walletRepository.findByProfileId(profileId)
                .orElseGet(() -> {
                    ProfileWallet wallet = new ProfileWallet(profileId);
                    ProfileWallet saved = walletRepository.save(wallet);
                    log.info("Created wallet for profile: {}", profileId.id());
                    return saved;
                });
    }

    public int getBalance(ProfileId profileId) {
        return getOrCreateWallet(profileId).getBalance();
    }

    public void awardCredits(ProfileId profileId, int amount, String description, String referenceId) {
        ProfileWallet wallet = getOrCreateWallet(profileId);
        wallet.addCredits(amount);
        walletRepository.save(wallet);

        CreditTransaction transaction = new CreditTransaction(
                profileId,
                CreditTransactionType.ACHIEVEMENT_REWARD,
                amount,
                wallet.getBalance(),
                description,
                referenceId
        );
        transactionRepository.save(transaction);

        log.info("💰 Awarded {} credits to profile {}: {}", amount, profileId.id(), description);
    }

    public void grantBonusCredits(ProfileId profileId, int amount, String description) {
        ProfileWallet wallet = getOrCreateWallet(profileId);
        wallet.addCredits(amount);
        walletRepository.save(wallet);

        CreditTransaction transaction = new CreditTransaction(
                profileId,
                CreditTransactionType.BONUS,
                amount,
                wallet.getBalance(),
                description,
                null
        );
        transactionRepository.save(transaction);

        log.info("🎁 Granted {} bonus credits to profile {}: {}", amount, profileId.id(), description);
    }

    public void grantCredits(ProfileId profileId, int amount, String description) {
        ProfileWallet wallet = getOrCreateWallet(profileId);
        wallet.addCredits(amount);
        walletRepository.save(wallet);

        CreditTransaction transaction = new CreditTransaction(
                profileId,
                CreditTransactionType.ADMIN_GRANT,
                amount,
                wallet.getBalance(),
                description,
                null
        );
        transactionRepository.save(transaction);

        log.info("👨‍💼 Admin granted {} credits to profile {}: {}", amount, profileId.id(), description);
    }

    public ProfileWallet getWallet(ProfileId profileId) {
        return getOrCreateWallet(profileId);
    }

    public StorePurchase purchaseItem(ProfileId profileId, StoreItemId itemId) {
        StoreItem item = storeItemRepository.findById(itemId)
                .orElseThrow(() -> new StoreItemNotFoundException(itemId));

        if (purchaseRepository.existsByProfileIdAndItemId(profileId, itemId)) {
            throw new ItemAlreadyOwnedException(itemId, profileId);
        }

        ProfileWallet wallet = getOrCreateWallet(profileId);

        if (!wallet.canAfford(item.getPrice())) {
            throw new InsufficientCreditsException(wallet.getBalance(), item.getPrice());
        }

        wallet.spendCredits(item.getPrice());
        walletRepository.save(wallet);

        StorePurchase purchase = new StorePurchase(profileId, itemId, item.getPrice());
        StorePurchase saved = purchaseRepository.save(purchase);

        CreditTransaction transaction = new CreditTransaction(
                profileId,
                CreditTransactionType.STORE_PURCHASE,
                -item.getPrice(),
                wallet.getBalance(),
                "Purchased: " + item.getName(),
                saved.getId().id()
        );
        transactionRepository.save(transaction);

        log.info("🛒 Profile {} purchased {} for {} credits",
                profileId.id(), item.getName(), item.getPrice());

        return saved;
    }

    public List<StorePurchase> getPurchaseHistory(ProfileId profileId) {
        return purchaseRepository.findByProfileId(profileId);
    }

    public List<StoreItem> getOwnedItems(ProfileId profileId) {
        List<StoreItemId> ownedIds = purchaseRepository.findOwnedItemIdsByProfileId(profileId);
        if (ownedIds.isEmpty()) {
            return List.of();
        }
        return storeItemRepository.findByIdIn(ownedIds);
    }

    public boolean ownsItem(ProfileId profileId, StoreItemId itemId) {
        return purchaseRepository.existsByProfileIdAndItemId(profileId, itemId);
    }

    public ProfileCustomization getOrCreateCustomization(ProfileId profileId) {
        return customizationRepository.findByProfileId(profileId)
                .orElseGet(() -> {
                    ProfileCustomization customization = new ProfileCustomization(profileId);
                    ProfileCustomization saved = customizationRepository.save(customization);
                    log.info("Created customization settings for profile: {}", profileId.id());
                    return saved;
                });
    }

    public ProfileCustomization equipItem(ProfileId profileId, StoreItemId itemId) {
        StoreItem item = storeItemRepository.findById(itemId)
                .orElseThrow(() -> new StoreItemNotFoundException(itemId));

        if (!purchaseRepository.existsByProfileIdAndItemId(profileId, itemId)) {
            throw new ItemNotOwnedException(itemId, profileId);
        }

        ProfileCustomization customization = getOrCreateCustomization(profileId);
        customization.equipItem(item.getCategory(), itemId);
        ProfileCustomization saved = customizationRepository.save(customization);

        log.info("👕 Profile {} equipped {} ({})", profileId.id(), item.getName(), item.getCategory());

        return saved;
    }

    public ProfileCustomization unequipItem(ProfileId profileId, StoreItemCategory category) {
        ProfileCustomization customization = getOrCreateCustomization(profileId);
        customization.unequipItem(category);
        ProfileCustomization saved = customizationRepository.save(customization);

        log.info("👕 Profile {} unequipped category {}", profileId.id(), category);

        return saved;
    }

    public List<CreditTransaction> getTransactionHistory(ProfileId profileId, int limit) {
        return transactionRepository.findByProfileIdOrderByCreatedAtDesc(profileId, limit);
    }

    public List<StoreItem> getItemsWithOwnership(ProfileId profileId) {
        List<StoreItem> allItems = storeItemRepository.findAllActive();
        Set<String> ownedIds = purchaseRepository.findOwnedItemIdsByProfileId(profileId)
                .stream()
                .map(StoreItemId::id)
                .collect(Collectors.toSet());

        return allItems;
    }
}
