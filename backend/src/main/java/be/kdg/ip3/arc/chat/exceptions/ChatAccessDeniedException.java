package be.kdg.ip3.arc.chat.exceptions;

import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.exception.ForbiddenException;

public class ChatAccessDeniedException extends ForbiddenException {
    
    public ChatAccessDeniedException(String message) {
        super(message, "CHAT_ACCESS_DENIED");
    }

    public static ChatAccessDeniedException notParticipant(ProfileId userId, ChatRoomId chatRoomId) {
        return new ChatAccessDeniedException(
            "User " + userId + " is not a participant of chat room " + chatRoomId
        );
    }
}
