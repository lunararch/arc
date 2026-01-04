package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomRepository;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryChatRoomRepository implements ChatRoomRepository {

    private final Map<String, ChatRoom> chatRooms = new ConcurrentHashMap<>();

    @Override
    public ChatRoom save(ChatRoom chatRoom) {
        chatRooms.put(chatRoom.getId().id(), chatRoom);
        return chatRoom;
    }

    @Override
    public Optional<ChatRoom> findById(ChatRoomId id) {
        return Optional.ofNullable(chatRooms.get(id.id()));
    }

    @Override
    public void delete(ChatRoom chatRoom) {
        chatRooms.remove(chatRoom.getId().id());
    }

    @Override
    public Optional<ChatRoom> findByLobbyId(LobbyId lobbyId) {
        return chatRooms.values().stream()
                .filter(cr -> cr.getGameSessionId() != null && cr.getGameSessionId().equals(lobbyId))
                .findFirst();
    }

    @Override
    public Optional<ChatRoom> findDirectChatBetween(ProfileId userId1, ProfileId userId2) {
        return chatRooms.values().stream()
                .filter(cr -> cr.getType() == ChatRoomType.DIRECT)
                .filter(cr -> cr.hasParticipant(userId1) && cr.hasParticipant(userId2))
                .findFirst();
    }

    @Override
    public List<ChatRoom> findByParticipantId(ProfileId userId) {
        return chatRooms.values().stream()
                .filter(cr -> cr.hasParticipant(userId))
                .collect(Collectors.toList());
    }

    public void clear() {
        chatRooms.clear();
    }

    public int count() {
        return chatRooms.size();
    }

    public List<ChatRoom> findAll() {
        return new ArrayList<>(chatRooms.values());
    }
}
