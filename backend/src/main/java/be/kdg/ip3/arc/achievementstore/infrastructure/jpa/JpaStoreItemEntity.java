package be.kdg.ip3.arc.achievementstore.infrastructure.jpa;

import be.kdg.ip3.arc.achievementstore.domain.StoreItem;
import be.kdg.ip3.arc.achievementstore.domain.StoreItemCategory;
import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "store_items", indexes = {
        @Index(name = "idx_store_item_category", columnList = "category"),
        @Index(name = "idx_store_item_active", columnList = "active")
})
@Getter
public class JpaStoreItemEntity {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private StoreItemCategory category;

    @Column(name = "price", nullable = false)
    private int price;

    @Column(name = "asset_url", length = 500)
    private String assetUrl;

    @Column(name = "preview_url", length = 500)
    private String previewUrl;

    @Column(name = "css_value", length = 500)
    private String cssValue;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "sort_order")
    private int sortOrder;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected JpaStoreItemEntity() {
    }

    public JpaStoreItemEntity(String id, String name, String description, StoreItemCategory category,
                              int price, String assetUrl, String previewUrl, String cssValue,
                              boolean active, int sortOrder, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.assetUrl = assetUrl;
        this.previewUrl = previewUrl;
        this.cssValue = cssValue;
        this.active = active;
        this.sortOrder = sortOrder;
        this.createdAt = createdAt;
    }

    public static JpaStoreItemEntity fromDomain(StoreItem item) {
        return new JpaStoreItemEntity(
                item.getId().id(),
                item.getName(),
                item.getDescription(),
                item.getCategory(),
                item.getPrice(),
                item.getAssetUrl(),
                item.getPreviewUrl(),
                item.getCssValue(),
                item.isActive(),
                item.getSortOrder(),
                item.getCreatedAt().dateTime()
        );
    }

    public StoreItem toDomain() {
        return StoreItem.reconstruct(
                StoreItemId.of(this.id),
                this.name,
                this.description,
                this.category,
                this.price,
                this.assetUrl,
                this.previewUrl,
                this.cssValue,
                this.active,
                this.sortOrder,
                ArcDateTime.of(this.createdAt)
        );
    }
}
