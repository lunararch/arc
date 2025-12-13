package be.kdg.ip3.arc.chat.infrastructure.jpa;

import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.shared.ChatMessageId;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "chat_messages", indexes = {
    @Index(name = "idx_chat_messages_room_id", columnList = "chat_room_id"),
    @Index(name = "idx_chat_messages_sent_at", columnList = "sent_at")
})
public class JpaChatMessageEntity {
    
    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "chat_room_id", nullable = false, length = 50)
    private String chatRoomId;

    @Column(name = "sender_id", nullable = false)
    private String senderId;

    @Column(name = "sender_username", nullable = false)
    private String senderUsername;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @Column(name = "edited", nullable = false)
    private boolean edited;

    @Column(name = "edited_at")
    private LocalDateTime editedAt;

    protected JpaChatMessageEntity() {
    }

    public JpaChatMessageEntity(String id, String chatRoomId, String senderId, String senderUsername,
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

    public static JpaChatMessageEntity fromDomain(ChatMessage message) {
        return new JpaChatMessageEntity(
                message.getId().id(),
                message.getChatRoomId().id(),
                message.getSenderId().id(),
                message.getSenderUsername(),
                message.getContent(),
                message.getSentAt().dateTime(),
                message.isEdited(),
                message.getEditedAt() != null ? message.getEditedAt().dateTime() : null
        );
    }

    public ChatMessage toDomain() {
        return ChatMessage.reconstruct(
                ChatMessageId.of(this.id),
                ChatRoomId.of(this.chatRoomId),
                ProfileId.of(this.senderId),
                this.senderUsername,
                this.content,
                ArcDateTime.of(this.sentAt),
                this.edited,
                this.editedAt != null ? ArcDateTime.of(this.editedAt) : null
        );
    }
}
