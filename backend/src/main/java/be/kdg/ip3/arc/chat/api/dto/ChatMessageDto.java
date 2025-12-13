package be.kdg.ip3.arc.chat.api.dto;

import be.kdg.ip3.arc.chat.domain.ChatMessage;

import java.time.LocalDateTime;

public record ChatMessageDto(
        String id,
        String chatRoomId,
        String senderId,
        String senderUsername,
        String content,
        LocalDateTime sentAt,
        boolean edited,
        LocalDateTime editedAt
) {
    public static ChatMessageDto from(ChatMessage message) {
        return new ChatMessageDto(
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
}
