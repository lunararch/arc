package be.kdg.ip3.arc.chat.shared;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record ChatMessageId(String id) {

    public ChatMessageId {
        Assert.notNull(id, "ChatMessageId cannot be null");
        Assert.hasText(id, "ChatMessageId cannot be empty");
    }

    public static ChatMessageId of(String value) {
        return new ChatMessageId(value);
    }

    public static ChatMessageId generate() {
        return new ChatMessageId("msg-" + UUID.randomUUID());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatMessageId that = (ChatMessageId) o;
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
