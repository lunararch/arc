package be.kdg.ip3.arc.chat.infrastructure;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomId;
import be.kdg.ip3.arc.chat.domain.ChatRoomRepository;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.chat.infrastructure.jpa.JpaChatRoomEntity;
import be.kdg.ip3.arc.chat.infrastructure.jpa.JpaChatRoomRepository;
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
    public Optional<ChatRoom> findByGameSessionId(String gameSessionId) {
        return jpaChatRoomRepository.findByGameSessionId(gameSessionId).map(JpaChatRoomEntity::toDomain);
    }

    @Override
    public List<ChatRoom> findByParticipantId(String participantId) {
        return jpaChatRoomRepository.findByParticipantId(participantId)
                .stream()
                .map(JpaChatRoomEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ChatRoom> findDirectChatBetween(String user1Id, String user2Id) {
        return jpaChatRoomRepository.findDirectChatBetween(ChatRoomType.DIRECT, user1Id, user2Id)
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
