package be.kdg.ip3.arc.chat.exceptions;

public class ChatRoomNotFoundException extends RuntimeException {
    
    public ChatRoomNotFoundException(String message) {
        super(message);
    }
    
    public ChatRoomNotFoundException(String chatRoomId, Throwable cause) {
        super("Chat room with ID " + chatRoomId + " not found", cause);
    }
    
    public static ChatRoomNotFoundException forId(String chatRoomId) {
        return new ChatRoomNotFoundException("Chat room with ID " + chatRoomId + " not found");
    }
    
    public static ChatRoomNotFoundException forGameSession(String gameSessionId) {
        return new ChatRoomNotFoundException("Chat room for game session " + gameSessionId + " not found");
    }
}
