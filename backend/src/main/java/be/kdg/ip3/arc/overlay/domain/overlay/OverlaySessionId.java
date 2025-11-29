package be.kdg.ip3.arc.overlay.domain.overlay;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record OverlaySessionId(String id) {

    public OverlaySessionId {
        Assert.notNull(id, "OverlaySessionId cannot be null");
        Assert.hasText(id, "OverlaySessionId cannot be empty");
    }

    public static OverlaySessionId generate() {
        return new OverlaySessionId("overlay-" + UUID.randomUUID());
    }

    public static OverlaySessionId of(String value) {
        return new OverlaySessionId(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OverlaySessionId that = (OverlaySessionId) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
