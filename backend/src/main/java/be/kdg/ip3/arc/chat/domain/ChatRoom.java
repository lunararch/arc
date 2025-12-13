package be.kdg.ip3.arc.chat.domain;

import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@AggregateRoot
public class ChatRoom {
    
    private final ChatRoomId id;
    private final String name;
    private final ChatRoomType type;
    private final LobbyId gameSessionId;
    private final Set<ProfileId> participantIds;
    private final ArcDateTime createdAt;
    private ArcDateTime lastActivityAt;

    public ChatRoom(String name, ChatRoomType type, LobbyId gameSessionId, Set<ProfileId> participantIds) {
        Assert.hasText(name, "Name cannot be null or empty");
        Assert.notNull(type, "ChatRoomType cannot be null");
        Assert.notEmpty(participantIds, "ParticipantIds cannot be null or empty");
        
        if (type == ChatRoomType.GAME) {
            Assert.hasText(gameSessionId.id(), "GameSessionId is required for GAME type chat rooms");
        }
        if (type == ChatRoomType.DIRECT && participantIds.size() != 2) {
            throw new IllegalArgumentException("DIRECT chat rooms must have exactly 2 participants");
        }
        
        this.id = ChatRoomId.generate();
        this.name = name;
        this.type = type;
        this.gameSessionId = gameSessionId;
        this.participantIds = new HashSet<>(participantIds);
        this.createdAt = ArcDateTime.now();
        this.lastActivityAt = ArcDateTime.now();
    }

    private ChatRoom(ChatRoomId id, String name, ChatRoomType type, LobbyId gameSessionId,
                     Set<ProfileId> participantIds, ArcDateTime createdAt, ArcDateTime lastActivityAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.gameSessionId = gameSessionId;
        this.participantIds = new HashSet<>(participantIds);
        this.createdAt = createdAt;
        this.lastActivityAt = lastActivityAt;
    }

    public static ChatRoom reconstruct(ChatRoomId id, String name, ChatRoomType type, LobbyId gameSessionId,
                                       Set<ProfileId> participantIds, ArcDateTime createdAt,
                                       ArcDateTime lastActivityAt) {
        return new ChatRoom(id, name, type, gameSessionId, participantIds, createdAt, lastActivityAt);
    }


    public static ChatRoom forGame(LobbyId gameSessionId, String gameName, Set<ProfileId> playerIds) {
        Set<ProfileId> humanPlayerIds = ProfileId.filterHumanPlayers(playerIds);
        
        if (humanPlayerIds.size() < 2) {
            return null;
        }

        return new ChatRoom(gameName + " Chat", ChatRoomType.GAME, gameSessionId, humanPlayerIds);
    }

    public static ChatRoom forDirectMessage(ProfileId user1Id, ProfileId user2Id, String roomName) {
        return new ChatRoom(roomName, ChatRoomType.DIRECT, null, Set.of(user1Id, user2Id));
    }

    public static ChatRoom forGroup(String name, Set<ProfileId> participantIds) {
        return new ChatRoom(name, ChatRoomType.GROUP, null, participantIds);
    }

    public boolean hasParticipant(ProfileId userId) {
        return participantIds.contains(userId);
    }

    public void addParticipant(ProfileId userId) {
        Assert.hasText(userId.id(), "UserId cannot be null or empty");
        
        if (type == ChatRoomType.DIRECT) {
            throw new IllegalStateException("Cannot add participants to a DIRECT chat room");
        }
        if (type == ChatRoomType.GAME) {
            throw new IllegalStateException("Cannot add participants to a GAME chat room directly");
        }
        
        participantIds.add(userId);
        updateLastActivity();
    }

    public void removeParticipant(ProfileId userId) {
        Assert.hasText(userId.id(), "UserId cannot be null or empty");
        
        if (type == ChatRoomType.DIRECT) {
            throw new IllegalStateException("Cannot remove participants from a DIRECT chat room");
        }
        if (type == ChatRoomType.GAME) {
            throw new IllegalStateException("Cannot remove participants from a GAME chat room directly - use leaveGameChat instead");
        }
        
        participantIds.remove(userId);
        updateLastActivity();
    }

    public void leaveGameChat(ProfileId userId) {
        Assert.hasText(userId.id(), "UserId cannot be null or empty");
        
        if (type != ChatRoomType.GAME) {
            throw new IllegalStateException("leaveGameChat can only be used on GAME chat rooms");
        }
        
        participantIds.remove(userId);
        updateLastActivity();
    }

    public void updateLastActivity() {
        this.lastActivityAt = ArcDateTime.now();
    }

    public Set<ProfileId> getParticipantIds() {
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
