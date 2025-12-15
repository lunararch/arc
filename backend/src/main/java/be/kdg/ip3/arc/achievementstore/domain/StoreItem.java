package be.kdg.ip3.arc.achievementstore.domain;

import be.kdg.ip3.arc.achievementstore.shared.StoreItemId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.Objects;


@Getter
@AggregateRoot
public class StoreItem {

    private final StoreItemId id;
    private final String name;
    private final String description;
    private final StoreItemCategory category;
    private final int price;
    private final String assetUrl;
    private final String previewUrl;
    private final String cssValue;
    private final boolean active;
    private final int sortOrder;
    private final ArcDateTime createdAt;

    public StoreItem(String name, String description, StoreItemCategory category,
                     int price, String assetUrl, String previewUrl, String cssValue, int sortOrder) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be null or empty");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        this.id = StoreItemId.generate();
        this.name = name.trim();
        this.description = description != null ? description.trim() : "";
        this.category = category;
        this.price = price;
        this.assetUrl = assetUrl;
        this.previewUrl = previewUrl;
        this.cssValue = cssValue;
        this.active = true;
        this.sortOrder = sortOrder;
        this.createdAt = ArcDateTime.now();
    }

    private StoreItem(StoreItemId id, String name, String description, StoreItemCategory category,
                      int price, String assetUrl, String previewUrl, String cssValue,
                      boolean active, int sortOrder, ArcDateTime createdAt) {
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

    public static StoreItem reconstruct(StoreItemId id, String name, String description,
                                        StoreItemCategory category, int price, String assetUrl,
                                        String previewUrl, String cssValue, boolean active,
                                        int sortOrder, ArcDateTime createdAt) {
        return new StoreItem(id, name, description, category, price, assetUrl, previewUrl,
                cssValue, active, sortOrder, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StoreItem storeItem = (StoreItem) o;
        return Objects.equals(id, storeItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "StoreItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", price=" + price +
                ", active=" + active +
                '}';
    }
}
