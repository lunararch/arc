package be.kdg.ip3.arc.lobby.domain.lobby;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record LobbyId(String id) {

    public LobbyId {
        Assert.notNull(id, "LobbyId cannot be null");
    }

    public static LobbyId generate() {
        return new LobbyId("lobby-" + UUID.randomUUID());
    }

    public static LobbyId of(String value) {
        return new LobbyId(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LobbyId lobbyId = (LobbyId) o;
        return Objects.equals(id, lobbyId.id);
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
