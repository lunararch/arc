package be.kdg.ip3.arc.chat.domain;

import be.kdg.ip3.arc.chat.shared.ChatMessageId;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatMessageRepository {
    
    ChatMessage save(ChatMessage message);
    
    Optional<ChatMessage> findById(ChatMessageId id);
    
    List<ChatMessage> findByChatRoomId(ChatRoomId chatRoomId);
    
    List<ChatMessage> findByChatRoomIdWithPagination(ChatRoomId chatRoomId, int limit, int offset);

    List<ChatMessage> findByChatRoomIdAfter(ChatRoomId chatRoomId, ArcDateTime after);
    
    void delete(ChatMessage message);
    
    void deleteAllByChatRoomId(ChatRoomId chatRoomId);
    
    long countByChatRoomId(ChatRoomId chatRoomId);
}
