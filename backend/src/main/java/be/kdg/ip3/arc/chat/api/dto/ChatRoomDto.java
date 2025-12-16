package be.kdg.ip3.arc.chat.api.dto;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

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
                chatRoom.getGameSessionId() != null ? chatRoom.getGameSessionId().id() : null,
                chatRoom.getParticipantIds().stream().map(ProfileId::id).collect(Collectors.toSet()),
                chatRoom.getCreatedAt().dateTime(),
                chatRoom.getLastActivityAt().dateTime()
        );
    }
}
