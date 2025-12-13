package be.kdg.ip3.arc.chat.exceptions;

import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;

public class ChatRoomNotFoundException extends RuntimeException {
    
    public ChatRoomNotFoundException(String message) {
        super(message);
    }

    public ChatRoomNotFoundException(ChatRoomId chatRoomId, Throwable cause) {
        super("Chat room with ID " + chatRoomId + " not found", cause);
    }

    public static ChatRoomNotFoundException forId(ChatRoomId chatRoomId) {
        return new ChatRoomNotFoundException("Chat room with ID " + chatRoomId + " not found");
    }

    public static ChatRoomNotFoundException forGameSession(LobbyId gameSessionId) {
        return new ChatRoomNotFoundException("Chat room for game session " + gameSessionId + " not found");
    }
}
