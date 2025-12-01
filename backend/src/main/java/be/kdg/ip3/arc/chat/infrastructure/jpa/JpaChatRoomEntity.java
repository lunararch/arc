package be.kdg.ip3.arc.chat.infrastructure.jpa;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomId;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Entity
@Table(name = "chat_rooms")
public class JpaChatRoomEntity {
    
    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ChatRoomType type;

    @Column(name = "game_session_id")
    private String gameSessionId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "chat_room_participants", joinColumns = @JoinColumn(name = "chat_room_id"))
    @Column(name = "participant_id")
    private Set<String> participantIds = new HashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_activity_at")
    private LocalDateTime lastActivityAt;

    protected JpaChatRoomEntity() {
    }

    public JpaChatRoomEntity(String id, String name, ChatRoomType type, String gameSessionId,
                             Set<String> participantIds, LocalDateTime createdAt, LocalDateTime lastActivityAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.gameSessionId = gameSessionId;
        this.participantIds = new HashSet<>(participantIds);
        this.createdAt = createdAt;
        this.lastActivityAt = lastActivityAt;
    }

    public static JpaChatRoomEntity fromDomain(ChatRoom chatRoom) {
        return new JpaChatRoomEntity(
                chatRoom.getId().id(),
                chatRoom.getName(),
                chatRoom.getType(),
                chatRoom.getGameSessionId(),
                chatRoom.getParticipantIds(),
                chatRoom.getCreatedAt(),
                chatRoom.getLastActivityAt()
        );
    }

    public ChatRoom toDomain() {
        return ChatRoom.reconstruct(
                ChatRoomId.of(this.id),
                this.name,
                this.type,
                this.gameSessionId,
                new HashSet<>(this.participantIds),
                this.createdAt,
                this.lastActivityAt
        );
    }
}
