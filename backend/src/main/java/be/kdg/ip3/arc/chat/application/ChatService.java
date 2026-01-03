package be.kdg.ip3.arc.chat.application;

import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatMessageRepository;
import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomRepository;
import be.kdg.ip3.arc.chat.exceptions.ChatAccessDeniedException;
import be.kdg.ip3.arc.chat.exceptions.ChatRoomNotFoundException;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ChatService implements ChatFacade {
    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    
    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ProfileFacade profileFacade;

    public ChatService(ChatRoomRepository chatRoomRepository, ChatMessageRepository chatMessageRepository, ProfileFacade profileFacade) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.profileFacade = profileFacade;
    }

    @Override
    public ChatRoom createGameChatRoom(LobbyId gameSessionId, String gameName, Set<ProfileId> playerIds) {
        return createGameChatRoomInternal(gameSessionId, gameName, playerIds);
    }

    @Override
    public void cleanupEmptyGameChatRoom(LobbyId gameSessionId) {
        log.info("Attempting to cleanup chat room for gameSessionId: {}", gameSessionId);
        
        var optionalRoom = chatRoomRepository.findByLobbyId(gameSessionId);

        if (optionalRoom.isEmpty()) {
            log.debug("Chat room not found for gameSessionId: {}, trying with lobby- prefix", gameSessionId);
            if (!gameSessionId.id().startsWith("lobby-")) {
                optionalRoom = chatRoomRepository.findByLobbyId(LobbyId.of("lobby-" + gameSessionId.id()));
            }
        }

        if (optionalRoom.isEmpty()) {
            log.warn("No chat room found for gameSessionId: {} (tried with and without lobby- prefix)", gameSessionId);
            return;
        }

        ChatRoom chatRoom = optionalRoom.get();
        log.debug("Found chat room {} for gameSessionId {}, type: {}",
                chatRoom.getId(), gameSessionId, chatRoom.getType());

        if (chatRoom.isGameChat()) {
            long messageCount = chatMessageRepository.countByChatRoomId(chatRoom.getId());
            log.info("Chat room {} has {} messages", chatRoom.getId(), messageCount);

            if (messageCount == 0) {
                chatRoomRepository.delete(chatRoom);
                log.info("Deleted empty game chat room {} for session: {}", chatRoom.getId(), gameSessionId);
            } else {
                log.info("Keeping chat room {} for session {} (has {} messages)",
                        chatRoom.getId(), gameSessionId, messageCount);
            }
        } else {
            log.debug("Chat room {} is not a game chat, skipping cleanup", chatRoom.getId());
        }
    }

    public ChatRoom createGameChatRoomInternal(LobbyId gameSessionId, String gameName, Set<ProfileId> playerIds) {
        return chatRoomRepository.findByLobbyId(gameSessionId)
                .orElseGet(() -> {
                    ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, gameName, playerIds);
                    if (chatRoom == null) {
                        return null;
                    }
                    return chatRoomRepository.save(chatRoom);
                });
    }

    public ChatRoom getOrCreateDirectChatRoom(ProfileId otherUserId) {
        ProfileId currentUserId = getCurrentProfileId();
        
        return chatRoomRepository.findDirectChatBetween(currentUserId, otherUserId)
                .orElseGet(() -> {
                    String roomName = "Direct Chat";
                    ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, roomName);
                    return chatRoomRepository.save(chatRoom);
                });
    }

    public ChatRoom getOrCreateDirectChatRoomByUsername(String otherUsername) {
        Profile otherProfile = profileFacade.getProfileByUsername(otherUsername);
        ProfileId otherUserId = ProfileId.of(otherProfile.getKeycloakId());
        return getOrCreateDirectChatRoom(otherUserId);
    }

    public ChatRoom createGroupChatRoom(String name, Set<ProfileId> participantIds) {
        ProfileId currentUserId = getCurrentProfileId();
        
        participantIds.add(currentUserId);
        
        ChatRoom chatRoom = ChatRoom.forGroup(name, participantIds);
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoom getChatRoom(ChatRoomId chatRoomId) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatRoom;
    }

    public ChatRoom getChatRoomByGameSession(LobbyId gameSessionId) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findByLobbyId(gameSessionId)
                .orElseThrow(() -> ChatRoomNotFoundException.forGameSession(gameSessionId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoom.getId());
        }
        
        return chatRoom;
    }

    public List<ChatRoom> getCurrentUserChatRooms() {
        ProfileId currentUserId = getCurrentProfileId();
        return chatRoomRepository.findByParticipantId(currentUserId);
    }

    public ChatRoom addParticipant(ChatRoomId chatRoomId, ProfileId userId) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        chatRoom.addParticipant(userId);
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoom removeParticipant(ChatRoomId chatRoomId, ProfileId userId) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        chatRoom.removeParticipant(userId);
        return chatRoomRepository.save(chatRoom);
    }

    public void leaveChatRoom(ChatRoomId chatRoomId) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        if (chatRoom.isGameChat()) {
            chatRoom.leaveGameChat(currentUserId);
            
            if (chatRoom.getParticipantIds().isEmpty()) {
                chatMessageRepository.deleteAllByChatRoomId(chatRoom.getId());
                chatRoomRepository.delete(chatRoom);
            } else {
                chatMessageRepository.countByChatRoomId(chatRoom.getId());
                chatRoomRepository.save(chatRoom);
            }
        } else {
            chatRoom.removeParticipant(currentUserId);
            
            if (chatRoom.getParticipantIds().isEmpty()) {
                chatMessageRepository.deleteAllByChatRoomId(chatRoom.getId());
                chatRoomRepository.delete(chatRoom);
            } else {
                chatRoomRepository.save(chatRoom);
            }
        }
    }

    public ChatMessage sendMessage(ChatRoomId chatRoomId, String content) {
        Profile currentProfile = profileFacade.getCurrentProfile();
        ProfileId currentUserId = ProfileId.of(currentProfile.getKeycloakId());

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        ChatMessage message = new ChatMessage(chatRoom.getId(), currentUserId, currentProfile.getUsername(), content);
        ChatMessage savedMessage = chatMessageRepository.save(message);
        
        chatRoom.updateLastActivity();
        chatRoomRepository.save(chatRoom);
        
        return savedMessage;
    }

    public List<ChatMessage> getMessages(ChatRoomId chatRoomId, int limit, int offset) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatMessageRepository.findByChatRoomIdWithPagination(chatRoom.getId(), limit, offset);
    }

    public List<ChatMessage> getMessagesSince(ChatRoomId chatRoomId, ArcDateTime since) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatMessageRepository.findByChatRoomIdAfter(chatRoom.getId(), since);
    }

    public long getMessageCount(ChatRoomId chatRoomId) {
        ProfileId currentUserId = getCurrentProfileId();

        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatMessageRepository.countByChatRoomId(chatRoom.getId());
    }

    private ProfileId getCurrentProfileId() {
        Profile currentProfile = profileFacade.getCurrentProfile();
        return ProfileId.of(currentProfile.getKeycloakId());
    }
}
