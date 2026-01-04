package be.kdg.ip3.arc.chat.exceptions;

import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.shared.exception.NotFoundException;

public class ChatRoomNotFoundException extends NotFoundException {
    
    public ChatRoomNotFoundException(String message) {
        super(message);
    }

    public static ChatRoomNotFoundException forId(ChatRoomId chatRoomId) {
        return new ChatRoomNotFoundException("Chat room with ID " + chatRoomId + " not found");
    }

    public static ChatRoomNotFoundException forGameSession(LobbyId gameSessionId) {
        return new ChatRoomNotFoundException("Chat room for game session " + gameSessionId + " not found");
    }
}
