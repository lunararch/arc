package be.kdg.ip3.arc.friendList.shared;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record FriendshipId(String id) {

    public FriendshipId {
        Assert.notNull(id, "FriendshipId cannot be null");
    }

    public static FriendshipId of(String value) {
        return new FriendshipId(value);
    }

    public static FriendshipId generate() {
        return new FriendshipId("friendship-" + UUID.randomUUID());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FriendshipId that = (FriendshipId) o;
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
