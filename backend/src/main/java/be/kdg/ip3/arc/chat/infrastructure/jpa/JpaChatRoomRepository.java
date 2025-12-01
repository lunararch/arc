package be.kdg.ip3.arc.chat.infrastructure.jpa;

import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JpaChatRoomRepository extends JpaRepository<JpaChatRoomEntity, String> {
    
    Optional<JpaChatRoomEntity> findByGameSessionId(String gameSessionId);
    
    @Query("SELECT cr FROM JpaChatRoomEntity cr WHERE :participantId MEMBER OF cr.participantIds ORDER BY cr.lastActivityAt DESC")
    List<JpaChatRoomEntity> findByParticipantId(@Param("participantId") String participantId);
    
    @Query("SELECT cr FROM JpaChatRoomEntity cr WHERE cr.type = :type AND :user1Id MEMBER OF cr.participantIds AND :user2Id MEMBER OF cr.participantIds")
    Optional<JpaChatRoomEntity> findDirectChatBetween(
            @Param("type") ChatRoomType type,
            @Param("user1Id") String user1Id,
            @Param("user2Id") String user2Id
    );
}
