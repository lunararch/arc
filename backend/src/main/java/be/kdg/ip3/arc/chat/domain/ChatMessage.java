package be.kdg.ip3.arc.chat.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Entity
public class ChatMessage {
    
    private final ChatMessageId id;
    private final ChatRoomId chatRoomId;
    private final String senderId;
    private final String senderUsername;
    private final String content;
    private final LocalDateTime sentAt;
    private boolean edited;
    private LocalDateTime editedAt;

    public ChatMessage(ChatRoomId chatRoomId, String senderId, String senderUsername, String content) {
        Assert.notNull(chatRoomId, "ChatRoomId cannot be null");
        Assert.hasText(senderId, "SenderId cannot be null or empty");
        Assert.hasText(senderUsername, "SenderUsername cannot be null or empty");
        Assert.hasText(content, "Content cannot be null or empty");
        
        this.id = ChatMessageId.generate();
        this.chatRoomId = chatRoomId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.sentAt = LocalDateTime.now();
        this.edited = false;
        this.editedAt = null;
    }

    private ChatMessage(ChatMessageId id, ChatRoomId chatRoomId, String senderId, String senderUsername,
                        String content, LocalDateTime sentAt, boolean edited, LocalDateTime editedAt) {
        this.id = id;
        this.chatRoomId = chatRoomId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.sentAt = sentAt;
        this.edited = edited;
        this.editedAt = editedAt;
    }

    public static ChatMessage reconstruct(ChatMessageId id, ChatRoomId chatRoomId, String senderId, 
                                          String senderUsername, String content, LocalDateTime sentAt,
                                          boolean edited, LocalDateTime editedAt) {
        return new ChatMessage(id, chatRoomId, senderId, senderUsername, content, sentAt, edited, editedAt);
    }

    public boolean isSentBy(String userId) {
        return Objects.equals(this.senderId, userId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatMessage that = (ChatMessage) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
