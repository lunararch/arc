package be.kdg.ip3.arc.lobby.shared;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record LobbyInviteId(String id) {

    public LobbyInviteId {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("LobbyInviteId cannot be null or blank");
        }
    }

    public static LobbyInviteId of(String id) {
        return new LobbyInviteId(id);
    }

    public static LobbyInviteId generate() {
        return new LobbyInviteId(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return id;
    }
}
