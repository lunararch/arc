package be.kdg.ip3.arc.chat.api.dto;

public record CreateDirectChatRequest(
        String otherUserId,
        String otherUsername
) {
}
