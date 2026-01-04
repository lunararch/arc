package be.kdg.ip3.arc.chat.exceptions;

import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class ChatMessageNotFoundException extends NotFoundException {
    
    public ChatMessageNotFoundException(String message) {
        super(message);
    }
    
    public static ChatMessageNotFoundException forId(String messageId) {
        return new ChatMessageNotFoundException("Chat message with ID " + messageId + " not found");
    }
}
