package be.kdg.ip3.arc.chat.shared;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record ChatRoomId(String id) {

    public ChatRoomId {
        Assert.notNull(id, "ChatRoomId cannot be null");
        Assert.hasText(id, "ChatRoomId cannot be empty");
    }

    public static ChatRoomId of(String value) {
        return new ChatRoomId(value);
    }

    public static ChatRoomId generate() {
        return new ChatRoomId("chatroom-" + UUID.randomUUID());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatRoomId that = (ChatRoomId) o;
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
