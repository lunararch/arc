package be.kdg.ip3.arc.chat.infrastructure;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomRepository;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.chat.infrastructure.jpa.JpaChatRoomEntity;
import be.kdg.ip3.arc.chat.infrastructure.jpa.JpaChatRoomRepository;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbChatRoomRepository implements ChatRoomRepository {
    
    private final JpaChatRoomRepository jpaChatRoomRepository;

    public DbChatRoomRepository(JpaChatRoomRepository jpaChatRoomRepository) {
        this.jpaChatRoomRepository = jpaChatRoomRepository;
    }

    @Override
    public ChatRoom save(ChatRoom chatRoom) {
        JpaChatRoomEntity entity = JpaChatRoomEntity.fromDomain(chatRoom);
        return jpaChatRoomRepository.save(entity).toDomain();
    }

    @Override
    public Optional<ChatRoom> findById(ChatRoomId id) {
        return jpaChatRoomRepository.findById(id.id()).map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public Optional<ChatRoom> findByLobbyId(LobbyId gameSessionId) {
        return jpaChatRoomRepository.findByGameSessionId(gameSessionId.id()).map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public List<ChatRoom> findByParticipantId(ProfileId participantId) {
        return jpaChatRoomRepository.findByParticipantId(participantId.id())
                .stream()
                .map(JpaChatRoomEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ChatRoom> findDirectChatBetween(ProfileId user1Id, ProfileId user2Id) {
        return jpaChatRoomRepository.findDirectChatBetween(ChatRoomType.DIRECT, user1Id.id(), user2Id.id())
                .map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public void delete(ChatRoom chatRoom) {
        jpaChatRoomRepository.deleteById(chatRoom.getId().id());
    }

    @Override
    public boolean existsById(ChatRoomId id) {
        return jpaChatRoomRepository.existsById(id.id());
    }
}
