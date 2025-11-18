package be.kdg.ip3.arc.profile.domain;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;

@ValueObject
public record ProfileId(String id) {

    public ProfileId {
        Assert.notNull(id, "ProfileId cannot be null");
    }

    public static ProfileId of(String value) {
        return new ProfileId(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProfileId profileId = (ProfileId) o;
        return Objects.equals(id, profileId.id);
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
