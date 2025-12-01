package be.kdg.ip3.arc.chat.api.dto;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;

import java.time.LocalDateTime;
import java.util.Set;

public record ChatRoomDto(
        String id,
        String name,
        ChatRoomType type,
        String gameSessionId,
        Set<String> participantIds,
        LocalDateTime createdAt,
        LocalDateTime lastActivityAt
) {
    public static ChatRoomDto from(ChatRoom chatRoom) {
        return new ChatRoomDto(
                chatRoom.getId().id(),
                chatRoom.getName(),
                chatRoom.getType(),
                chatRoom.getGameSessionId(),
                chatRoom.getParticipantIds(),
                chatRoom.getCreatedAt(),
                chatRoom.getLastActivityAt()
        );
    }
}
