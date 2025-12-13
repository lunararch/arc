package be.kdg.ip3.arc.chat.infrastructure;

import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatMessageRepository;
import be.kdg.ip3.arc.chat.infrastructure.jpa.JpaChatMessageEntity;
import be.kdg.ip3.arc.chat.infrastructure.jpa.JpaChatMessageRepository;
import be.kdg.ip3.arc.chat.shared.ChatMessageId;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbChatMessageRepository implements ChatMessageRepository {
    
    private final JpaChatMessageRepository jpaChatMessageRepository;

    public DbChatMessageRepository(JpaChatMessageRepository jpaChatMessageRepository) {
        this.jpaChatMessageRepository = jpaChatMessageRepository;
    }

    @Override
    public ChatMessage save(ChatMessage message) {
        JpaChatMessageEntity entity = JpaChatMessageEntity.fromDomain(message);
        return jpaChatMessageRepository.save(entity).toDomain();
    }

    @Override
    public Optional<ChatMessage> findById(ChatMessageId id) {
        return jpaChatMessageRepository.findById(id.id()).map(JpaChatMessageEntity::toDomain);
    }

    @Override
    public List<ChatMessage> findByChatRoomId(ChatRoomId chatRoomId) {
        return jpaChatMessageRepository.findByChatRoomIdOrderBySentAtAsc(chatRoomId.id())
                .stream()
                .map(JpaChatMessageEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatMessage> findByChatRoomIdWithPagination(ChatRoomId chatRoomId, int limit, int offset) {
        Pageable pageable = PageRequest.of(offset / limit, limit);
        List<ChatMessage> messages = jpaChatMessageRepository.findByChatRoomIdWithPagination(chatRoomId.id(), pageable)
                .stream()
                .map(JpaChatMessageEntity::toDomain)
                .collect(Collectors.toList());
        
        Collections.reverse(messages);
        return messages;
    }

    @Override
    public List<ChatMessage> findByChatRoomIdAfter(ChatRoomId chatRoomId, ArcDateTime after) {
        return jpaChatMessageRepository.findByChatRoomIdAndSentAtAfter(chatRoomId.id(), after.dateTime())
                .stream()
                .map(JpaChatMessageEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(ChatMessage message) {
        jpaChatMessageRepository.deleteById(message.getId().id());
    }

    @Override
    public void deleteAllByChatRoomId(ChatRoomId chatRoomId) {
        jpaChatMessageRepository.deleteAllByChatRoomId(chatRoomId.id());
    }

    @Override
    public long countByChatRoomId(ChatRoomId chatRoomId) {
        return jpaChatMessageRepository.countByChatRoomId(chatRoomId.id());
    }
}
