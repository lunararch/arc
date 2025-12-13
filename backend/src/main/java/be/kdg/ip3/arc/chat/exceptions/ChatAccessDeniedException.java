package be.kdg.ip3.arc.chat.exceptions;

import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

public class ChatAccessDeniedException extends RuntimeException {
    
    public ChatAccessDeniedException(String message) {
        super(message);
    }

    public static ChatAccessDeniedException notParticipant(ProfileId userId, ChatRoomId chatRoomId) {
        return new ChatAccessDeniedException(
            "User " + userId + " is not a participant of chat room " + chatRoomId
        );
    }
}
