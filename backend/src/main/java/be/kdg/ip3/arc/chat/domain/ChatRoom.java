package be.kdg.ip3.arc.chat.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@AggregateRoot
public class ChatRoom {
    
    private final ChatRoomId id;
    private final String name;
    private final ChatRoomType type;
    private final String gameSessionId;
    private final Set<String> participantIds;
    private final LocalDateTime createdAt;
    private LocalDateTime lastActivityAt;

    public ChatRoom(String name, ChatRoomType type, String gameSessionId, Set<String> participantIds) {
        Assert.hasText(name, "Name cannot be null or empty");
        Assert.notNull(type, "ChatRoomType cannot be null");
        Assert.notEmpty(participantIds, "ParticipantIds cannot be null or empty");
        
        if (type == ChatRoomType.GAME) {
            Assert.hasText(gameSessionId, "GameSessionId is required for GAME type chat rooms");
        }
        if (type == ChatRoomType.DIRECT && participantIds.size() != 2) {
            throw new IllegalArgumentException("DIRECT chat rooms must have exactly 2 participants");
        }
        
        this.id = ChatRoomId.generate();
        this.name = name;
        this.type = type;
        this.gameSessionId = gameSessionId;
        this.participantIds = new HashSet<>(participantIds);
        this.createdAt = LocalDateTime.now();
        this.lastActivityAt = LocalDateTime.now();
    }

    private ChatRoom(ChatRoomId id, String name, ChatRoomType type, String gameSessionId,
                     Set<String> participantIds, LocalDateTime createdAt, LocalDateTime lastActivityAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.gameSessionId = gameSessionId;
        this.participantIds = new HashSet<>(participantIds);
        this.createdAt = createdAt;
        this.lastActivityAt = lastActivityAt;
    }

    public static ChatRoom reconstruct(ChatRoomId id, String name, ChatRoomType type, String gameSessionId,
                                        Set<String> participantIds, LocalDateTime createdAt, 
                                        LocalDateTime lastActivityAt) {
        return new ChatRoom(id, name, type, gameSessionId, participantIds, createdAt, lastActivityAt);
    }


    public static ChatRoom forGame(String gameSessionId, String gameName, Set<String> playerIds) {
        Set<String> humanPlayerIds = PlayerId.filterHumanPlayers(playerIds);
        
        if (humanPlayerIds.size() < 2) {
            return null;
        }
        
        return new ChatRoom(gameName + " Chat", ChatRoomType.GAME, gameSessionId, humanPlayerIds);
    }

    public static ChatRoom forDirectMessage(String user1Id, String user2Id, String roomName) {
        return new ChatRoom(roomName, ChatRoomType.DIRECT, null, Set.of(user1Id, user2Id));
    }

    public static ChatRoom forGroup(String name, Set<String> participantIds) {
        return new ChatRoom(name, ChatRoomType.GROUP, null, participantIds);
    }

    public boolean hasParticipant(String userId) {
        return participantIds.contains(userId);
    }

    public void addParticipant(String userId) {
        Assert.hasText(userId, "UserId cannot be null or empty");
        
        if (type == ChatRoomType.DIRECT) {
            throw new IllegalStateException("Cannot add participants to a DIRECT chat room");
        }
        if (type == ChatRoomType.GAME) {
            throw new IllegalStateException("Cannot add participants to a GAME chat room directly");
        }
        
        participantIds.add(userId);
        updateLastActivity();
    }

    public void removeParticipant(String userId) {
        Assert.hasText(userId, "UserId cannot be null or empty");
        
        if (type == ChatRoomType.DIRECT) {
            throw new IllegalStateException("Cannot remove participants from a DIRECT chat room");
        }
        if (type == ChatRoomType.GAME) {
            throw new IllegalStateException("Cannot remove participants from a GAME chat room directly - use leaveGameChat instead");
        }
        
        participantIds.remove(userId);
        updateLastActivity();
    }

    public void leaveGameChat(String userId) {
        Assert.hasText(userId, "UserId cannot be null or empty");
        
        if (type != ChatRoomType.GAME) {
            throw new IllegalStateException("leaveGameChat can only be used on GAME chat rooms");
        }
        
        participantIds.remove(userId);
        updateLastActivity();
    }

    public void updateLastActivity() {
        this.lastActivityAt = LocalDateTime.now();
    }

    public Set<String> getParticipantIds() {
        return Collections.unmodifiableSet(participantIds);
    }

    public boolean isGameChat() {
        return type == ChatRoomType.GAME;
    }

    public boolean isDirectChat() {
        return type == ChatRoomType.DIRECT;
    }

    public boolean isGroupChat() {
        return type == ChatRoomType.GROUP;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatRoom chatRoom = (ChatRoom) o;
        return Objects.equals(id, chatRoom.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
