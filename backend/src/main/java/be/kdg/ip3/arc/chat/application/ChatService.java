package be.kdg.ip3.arc.chat.application;

import be.kdg.ip3.arc.chat.domain.*;
import be.kdg.ip3.arc.chat.exceptions.ChatAccessDeniedException;
import be.kdg.ip3.arc.chat.exceptions.ChatRoomNotFoundException;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ChatService {
    
    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ProfileService profileService;

    public ChatService(ChatRoomRepository chatRoomRepository, ChatMessageRepository chatMessageRepository, ProfileService profileService) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.profileService = profileService;
    }

    public ChatRoom createGameChatRoom(String gameSessionId, String gameName, Set<String> playerIds) {
        return chatRoomRepository.findByGameSessionId(gameSessionId)
                .orElseGet(() -> {
                    ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, gameName, playerIds);
                    if (chatRoom == null) {
                        return null;
                    }
                    return chatRoomRepository.save(chatRoom);
                });
    }
    
    public ChatRoom getOrCreateDirectChatRoom(String otherUserId) {
        String currentUserId = getCurrentUserId();
        
        return chatRoomRepository.findDirectChatBetween(currentUserId, otherUserId)
                .orElseGet(() -> {
                    String roomName = "Direct Chat";
                    ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, roomName);
                    return chatRoomRepository.save(chatRoom);
                });
    }

    public ChatRoom getOrCreateDirectChatRoomByUsername(String otherUsername) {
        Profile otherProfile = profileService.getProfileByUsername(otherUsername);
        String otherUserId = otherProfile.getKeycloakId();
        return getOrCreateDirectChatRoom(otherUserId);
    }

    public ChatRoom createGroupChatRoom(String name, Set<String> participantIds) {
        String currentUserId = getCurrentUserId();
        
        participantIds.add(currentUserId);
        
        ChatRoom chatRoom = ChatRoom.forGroup(name, participantIds);
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoom getChatRoom(String chatRoomId) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatRoom;
    }

    public ChatRoom getChatRoomByGameSession(String gameSessionId) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findByGameSessionId(gameSessionId)
                .orElseThrow(() -> ChatRoomNotFoundException.forGameSession(gameSessionId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoom.getId().id());
        }
        
        return chatRoom;
    }

    public List<ChatRoom> getCurrentUserChatRooms() {
        String currentUserId = getCurrentUserId();
        return chatRoomRepository.findByParticipantId(currentUserId);
    }

    public ChatRoom addParticipant(String chatRoomId, String userId) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        chatRoom.addParticipant(userId);
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoom removeParticipant(String chatRoomId, String userId) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        chatRoom.removeParticipant(userId);
        return chatRoomRepository.save(chatRoom);
    }

    public void leaveChatRoom(String chatRoomId) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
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

    public ChatMessage sendMessage(String chatRoomId, String content) {
        String currentUserId = getCurrentUserId();
        String currentUsername = getCurrentUsername();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        ChatMessage message = new ChatMessage(chatRoom.getId(), currentUserId, currentUsername, content);
        ChatMessage savedMessage = chatMessageRepository.save(message);
        
        chatRoom.updateLastActivity();
        chatRoomRepository.save(chatRoom);
        
        return savedMessage;
    }

    public List<ChatMessage> getMessages(String chatRoomId, int limit, int offset) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatMessageRepository.findByChatRoomIdWithPagination(chatRoom.getId(), limit, offset);
    }

    public List<ChatMessage> getMessagesSince(String chatRoomId, LocalDateTime since) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatMessageRepository.findByChatRoomIdAfter(chatRoom.getId(), since);
    }

    public long getMessageCount(String chatRoomId) {
        String currentUserId = getCurrentUserId();
        
        ChatRoom chatRoom = chatRoomRepository.findById(ChatRoomId.of(chatRoomId))
                .orElseThrow(() -> ChatRoomNotFoundException.forId(chatRoomId));
        
        if (!chatRoom.hasParticipant(currentUserId)) {
            throw ChatAccessDeniedException.notParticipant(currentUserId, chatRoomId);
        }
        
        return chatMessageRepository.countByChatRoomId(chatRoom.getId());
    }

    public void cleanupEmptyGameChatRoom(String gameSessionId) {
        var optionalRoom = chatRoomRepository.findByGameSessionId(gameSessionId);
        
        if (optionalRoom.isEmpty() && !gameSessionId.startsWith("lobby-")) {
            optionalRoom = chatRoomRepository.findByGameSessionId("lobby-" + gameSessionId);
        }
        
        optionalRoom.ifPresent(chatRoom -> {
            if (chatRoom.isGameChat()) {
                long messageCount = chatMessageRepository.countByChatRoomId(chatRoom.getId());
                if (messageCount == 0) {
                    chatRoomRepository.delete(chatRoom);
                    org.slf4j.LoggerFactory.getLogger(ChatService.class)
                        .info("Deleted empty game chat room for session: {}", gameSessionId);
                }
            }
        });
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new RuntimeException("No authenticated user found");
        }

        return jwt.getSubject();
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new RuntimeException("No authenticated user found");
        }

        String username = jwt.getClaimAsString("preferred_username");
        
        if (username == null || username.isEmpty()) {
            throw new RuntimeException("Username not found in token");
        }
        
        return username;
    }
}
