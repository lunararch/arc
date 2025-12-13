package be.kdg.ip3.arc.chat.application;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.Set;

public interface ChatFacade {

    ChatRoom createGameChatRoom(LobbyId gameSessionId, String gameName, Set<ProfileId> playerIds);

    void cleanupEmptyGameChatRoom(LobbyId gameSessionId);
}
