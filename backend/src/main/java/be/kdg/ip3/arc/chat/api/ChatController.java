package be.kdg.ip3.arc.chat.api;

import be.kdg.ip3.arc.chat.api.dto.*;
import be.kdg.ip3.arc.chat.application.ChatService;
import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatRoom;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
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
        ChatRoom chatRoom = chatService.getChatRoom(roomId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @GetMapping("/rooms/game/{gameSessionId}")
    public ResponseEntity<ChatRoomDto> getChatRoomByGameSession(@PathVariable String gameSessionId) {
        ChatRoom chatRoom = chatService.getChatRoomByGameSession(gameSessionId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/game")
    public ResponseEntity<ChatRoomDto> createGameChatRoom(@Valid @RequestBody CreateGameChatRequest request) {
        ChatRoom chatRoom = chatService.createGameChatRoom(
                request.gameSessionId(),
                request.gameName(),
                request.playerIds()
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
            chatRoom = chatService.getOrCreateDirectChatRoom(request.otherUserId());
        } else {
            throw new IllegalArgumentException("Either otherUserId or otherUsername must be provided");
        }
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/group")
    public ResponseEntity<ChatRoomDto> createGroupChatRoom(@Valid @RequestBody CreateGroupChatRequest request) {
        ChatRoom chatRoom = chatService.createGroupChatRoom(request.name(), request.participantIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/{roomId}/participants")
    public ResponseEntity<ChatRoomDto> addParticipant(
            @PathVariable String roomId,
            @Valid @RequestBody AddParticipantRequest request) {
        ChatRoom chatRoom = chatService.addParticipant(roomId, request.userId());
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @DeleteMapping("/rooms/{roomId}/participants/{userId}")
    public ResponseEntity<ChatRoomDto> removeParticipant(
            @PathVariable String roomId,
            @PathVariable String userId) {
        ChatRoom chatRoom = chatService.removeParticipant(roomId, userId);
        return ResponseEntity.ok(ChatRoomDto.from(chatRoom));
    }

    @PostMapping("/rooms/{roomId}/leave")
    public ResponseEntity<Void> leaveChatRoom(@PathVariable String roomId) {
        chatService.leaveChatRoom(roomId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ChatMessageDto> sendMessage(
            @PathVariable String roomId,
            @Valid @RequestBody SendMessageRequest request) {
        ChatMessage message = chatService.sendMessage(roomId, request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(ChatMessageDto.from(message));
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<List<ChatMessageDto>> getMessages(
            @PathVariable String roomId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        List<ChatMessage> messages = chatService.getMessages(roomId, limit, offset);
        List<ChatMessageDto> dtos = messages.stream()
                .map(ChatMessageDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/rooms/{roomId}/messages/since")
    public ResponseEntity<List<ChatMessageDto>> getMessagesSince(
            @PathVariable String roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        List<ChatMessage> messages = chatService.getMessagesSince(roomId, since);
        List<ChatMessageDto> dtos = messages.stream()
                .map(ChatMessageDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/rooms/{roomId}/messages/count")
    public ResponseEntity<Long> getMessageCount(@PathVariable String roomId) {
        long count = chatService.getMessageCount(roomId);
        return ResponseEntity.ok(count);
    }
}
