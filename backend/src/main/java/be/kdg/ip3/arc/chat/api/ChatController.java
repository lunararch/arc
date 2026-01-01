package be.kdg.ip3.arc.chat.api;

import be.kdg.ip3.arc.chat.api.dto.*;
import be.kdg.ip3.arc.chat.application.ChatService;
import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.shared.ArcDateTime;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    private final ChatService chatService;
    private final ProfileFacade profileFacade;

    public ChatController(ChatService chatService, ProfileFacade profileFacade) {
        this.chatService = chatService;
        this.profileFacade = profileFacade;
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<ChatRoomDto>> getChatRooms() {
        List<ChatRoom> chatRooms = chatService.getCurrentUserChatRooms();
        List<ChatRoomDto> dtos = chatRooms.stream()
                .map(ChatRoomDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<ChatRoomDto> getChatRoom(@PathVariable String roomId) {
        ChatRoomId chatRoomId = ChatRoomId.of(roomId);
        ChatRoom chatRoom = chatService.getChatRoom(chatRoomId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @GetMapping("/rooms/game/{gameSessionId}")
    public ResponseEntity<ChatRoomDto> getChatRoomByGameSession(@PathVariable String gameSessionId) {
        LobbyId gameSesId = LobbyId.of(gameSessionId);
        ChatRoom chatRoom = chatService.getChatRoomByGameSession(gameSesId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/game")
    public ResponseEntity<ChatRoomDto> createGameChatRoom(@Valid @RequestBody CreateGameChatRequest request) {
        Set<ProfileId> keycloakIds = request.playerIds().stream()
                .map(profileIdString -> {
                    try {
                        ProfileId providedId = ProfileId.of(profileIdString);
                        Profile profile = profileFacade.getProfileById(providedId);
                        return ProfileId.of(profile.getKeycloakId());
                    } catch (Exception e) {
                        return ProfileId.of(profileIdString);
                    }
                })
                .collect(Collectors.toSet());

        LobbyId gameSessionId = LobbyId.of(request.gameSessionId());

        ChatRoom chatRoom = chatService.createGameChatRoom(
                gameSessionId,
                request.gameName(),
                keycloakIds
        );
        
        if (chatRoom == null) {
            return ResponseEntity.noContent().build();
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/direct")
    public ResponseEntity<ChatRoomDto> createOrGetDirectChat(@Valid @RequestBody CreateDirectChatRequest request) {
        ChatRoom chatRoom;

        if (request.otherUsername() != null && !request.otherUsername().isBlank()) {
            chatRoom = chatService.getOrCreateDirectChatRoomByUsername(request.otherUsername());
        } else if (request.otherUserId() != null && !request.otherUserId().isBlank()) {
            ProfileId playerId = ProfileId.of(request.otherUserId());
            chatRoom = chatService.getOrCreateDirectChatRoom(playerId);
        } else {
            throw new IllegalArgumentException("Either otherUserId or otherUsername must be provided");
        }
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/group")
    public ResponseEntity<ChatRoomDto> createGroupChatRoom(@Valid @RequestBody CreateGroupChatRequest request) {
        Set<ProfileId> participantIds = request.participantIds().stream()
                .map(ProfileId::of)
                .collect(Collectors.toSet());
        ChatRoom chatRoom = chatService.createGroupChatRoom(request.name(), participantIds);
        return ResponseEntity.status(HttpStatus.CREATED).body(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/{roomId}/participants")
    public ResponseEntity<ChatRoomDto> addParticipant(
            @PathVariable String roomId,
            @Valid @RequestBody AddParticipantRequest request) {
        ChatRoomId chatRoomId = ChatRoomId.of(roomId);
        ProfileId playerId = ProfileId.of(request.userId());
        ChatRoom chatRoom = chatService.addParticipant(chatRoomId, playerId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @DeleteMapping("/rooms/{roomId}/participants/{userId}")
    public ResponseEntity<ChatRoomDto> removeParticipant(
            @PathVariable String roomId,
            @PathVariable String userId) {
        ChatRoomId chatRoomId = ChatRoomId.of(roomId);
        ProfileId playerId = ProfileId.of(userId);

        ChatRoom chatRoom = chatService.removeParticipant(chatRoomId, playerId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/{roomId}/leave")
    public ResponseEntity<Void> leaveChatRoom(@PathVariable String roomId) {
        chatService.leaveChatRoom(ChatRoomId.of(roomId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ChatMessageDto> sendMessage(
            @PathVariable String roomId,
            @Valid @RequestBody SendMessageRequest request) {
        ChatMessage message = chatService.sendMessage(ChatRoomId.of(roomId), request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(ChatMessageDto.from(message));
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
            @PathVariable String roomId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        List<ChatMessage> messages = chatService.getMessages(ChatRoomId.of(roomId), limit, offset);
        List<ChatMessageDto> dtos = messages.stream()
                .map(ChatMessageDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/rooms/{roomId}/messages/since")
    public ResponseEntity<List<ChatMessageDto>> getMessagesSince(
            @PathVariable String roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {

        ChatRoomId chatRoomId = ChatRoomId.of(roomId);
        ArcDateTime sinceArcDateTime = ArcDateTime.of(since);

        List<ChatMessage> messages = chatService.getMessagesSince(chatRoomId, sinceArcDateTime);
        List<ChatMessageDto> dtos = messages.stream()
                .map(ChatMessageDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/rooms/{roomId}/messages/count")
    public ResponseEntity<Long> getMessageCount(@PathVariable String roomId) {
        long count = chatService.getMessageCount(ChatRoomId.of(roomId));
        return ResponseEntity.ok(count);
    }
}
