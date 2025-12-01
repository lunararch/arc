package be.kdg.ip3.arc.chat.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository {
    
    ChatRoom save(ChatRoom chatRoom);
    
    Optional<ChatRoom> findById(ChatRoomId id);
    
    Optional<ChatRoom> findByGameSessionId(String gameSessionId);
    
    List<ChatRoom> findByParticipantId(String participantId);
    
    Optional<ChatRoom> findDirectChatBetween(String user1Id, String user2Id);
    
    void delete(ChatRoom chatRoom);
    
    boolean existsById(ChatRoomId id);
}
