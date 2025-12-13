package be.kdg.ip3.arc.chat.domain;

import be.kdg.ip3.arc.chat.shared.ChatMessageId;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.util.Assert;

import java.util.Objects;

@Getter
@Entity
public class ChatMessage {

    private static final int MAX_CONTENT_LENGTH = 2000;
    private static final int EDIT_TIME_LIMIT_MINUTES = 15;
    
    private final ChatMessageId id;
    private final ChatRoomId chatRoomId;
    private final ProfileId senderId;
    private final String senderUsername;
    private String content;
    private final ArcDateTime sentAt;
    private ArcDateTime editedAt;
    private boolean edited;


    public ChatMessage(ChatRoomId chatRoomId, ProfileId senderId, String senderUsername, String content) {
        Assert.notNull(chatRoomId, "ChatRoomId cannot be null");
        Assert.hasText(senderId.toString(), "SenderId cannot be null or empty");
        Assert.hasText(senderUsername, "SenderUsername cannot be null or empty");
        validateContent(content);
        
        this.id = ChatMessageId.generate();
        this.chatRoomId = chatRoomId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content.trim();
        this.sentAt = ArcDateTime.now();
        this.edited = false;
        this.editedAt = null;
    }

    private ChatMessage(ChatMessageId id, ChatRoomId chatRoomId, ProfileId senderId, String senderUsername,
                        String content, ArcDateTime sentAt, boolean edited, ArcDateTime editedAt) {
        this.id = id;
        this.chatRoomId = chatRoomId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.sentAt = sentAt;
        this.edited = edited;
        this.editedAt = editedAt;
    }

    public static ChatMessage reconstruct(ChatMessageId id, ChatRoomId chatRoomId, ProfileId senderId,
                                          String senderUsername, String content, ArcDateTime sentAt,
                                          boolean edited, ArcDateTime editedAt) {
        return new ChatMessage(id, chatRoomId, senderId, senderUsername, content, sentAt, edited, editedAt);
    }

    private static void validateContent(String content) {
        Assert.hasText(content, "Content cannot be null or empty");
        if (content.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Message content cannot exceed " + MAX_CONTENT_LENGTH + " characters");
        }
    }

    public void edit(String newContent, ProfileId editingUserId) {
        if (!isSentBy(editingUserId)) {
            throw new IllegalStateException("Only the sender can edit this message");
        }
        if (!canBeEdited()) {
            throw new IllegalStateException("Message can no longer be edited (time limit exceeded)");
        }
        validateContent(newContent);

        this.content = newContent.trim();
        this.edited = true;
        this.editedAt = ArcDateTime.now();
    }

    public boolean canBeEdited() {
        return ArcDateTime.isAfter(
                ArcDateTime.addMinutes(sentAt, EDIT_TIME_LIMIT_MINUTES),
                ArcDateTime.now()
        );
    }

    public boolean canBeDeletedBy(ProfileId userId) {
        return isSentBy(userId);
    }

    public boolean isSentBy(ProfileId userId) {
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
