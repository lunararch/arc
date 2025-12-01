package be.kdg.ip3.arc.chat.exceptions;

public class ChatAccessDeniedException extends RuntimeException {
    
    public ChatAccessDeniedException(String message) {
        super(message);
    }
    
    public static ChatAccessDeniedException notParticipant(String userId, String chatRoomId) {
        return new ChatAccessDeniedException(
            "User " + userId + " is not a participant of chat room " + chatRoomId
        );
    }
    
    public static ChatAccessDeniedException notMessageOwner(String userId, String messageId) {
        return new ChatAccessDeniedException(
            "User " + userId + " is not the owner of message " + messageId
        );
    }
}
