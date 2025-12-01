package be.kdg.ip3.arc.chat.infrastructure.jpa;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaChatMessageRepository extends JpaRepository<JpaChatMessageEntity, String> {
    
    List<JpaChatMessageEntity> findByChatRoomIdOrderBySentAtAsc(String chatRoomId);
    
    @Query("SELECT m FROM JpaChatMessageEntity m WHERE m.chatRoomId = :chatRoomId ORDER BY m.sentAt DESC")
    List<JpaChatMessageEntity> findByChatRoomIdWithPagination(@Param("chatRoomId") String chatRoomId, Pageable pageable);
    
    @Query("SELECT m FROM JpaChatMessageEntity m WHERE m.chatRoomId = :chatRoomId AND m.sentAt > :after ORDER BY m.sentAt ASC")
    List<JpaChatMessageEntity> findByChatRoomIdAndSentAtAfter(
            @Param("chatRoomId") String chatRoomId,
            @Param("after") LocalDateTime after
    );
    
    long countByChatRoomId(String chatRoomId);
    
    @Modifying
    @Query("DELETE FROM JpaChatMessageEntity m WHERE m.chatRoomId = :chatRoomId")
    void deleteAllByChatRoomId(@Param("chatRoomId") String chatRoomId);
}
