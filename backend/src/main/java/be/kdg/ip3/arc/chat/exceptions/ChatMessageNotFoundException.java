package be.kdg.ip3.arc.chat.exceptions;

public class ChatMessageNotFoundException extends RuntimeException {
    
    public ChatMessageNotFoundException(String message) {
        super(message);
    }
    
    public static ChatMessageNotFoundException forId(String messageId) {
        return new ChatMessageNotFoundException("Chat message with ID " + messageId + " not found");
    }
}
