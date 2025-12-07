package be.kdg.ip3.arc.chat;

import be.kdg.ip3.arc.TestcontainersConfig;
import be.kdg.ip3.arc.chat.api.dto.*;
import be.kdg.ip3.arc.chat.application.ChatService;
import be.kdg.ip3.arc.chat.domain.*;
import be.kdg.ip3.arc.chat.exceptions.ChatAccessDeniedException;
import be.kdg.ip3.arc.chat.exceptions.ChatRoomNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@SpringBootTest
@DisplayName("ChatController")
class ChatControllerTest {

    private static final String TEST_USER_ID = "test-user-123";
    private static final String TEST_USERNAME = "testuser";
    @Autowired
    MockMvcTester mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockitoBean
    ChatService chatService;

    private JwtRequestPostProcessor playerJwt() {
        return jwt()
                .jwt(j -> j.subject(TEST_USER_ID).claim("preferred_username", TEST_USERNAME))
                .authorities(new SimpleGrantedAuthority("ROLE_player"));
    }

    @Nested
    @DisplayName("GET /api/chat/rooms")
    class GetChatRoomsTests {

        @Test
        @DisplayName("with authentication returns user rooms")
        void withAuthentication_returnsUserRooms() {
            ChatRoom room1 = ChatRoom.reconstruct(
                    ChatRoomId.of("room-1"),
                    "Room 1",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            ChatRoom room2 = ChatRoom.reconstruct(
                    ChatRoomId.of("room-2"),
                    "Room 2",
                    ChatRoomType.DIRECT,
                    null,
                    Set.of(TEST_USER_ID, "user-3"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.getCurrentUserChatRooms()).thenReturn(List.of(room1, room2));

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].id", value -> value.assertThat().isEqualTo("room-1"))
                    .hasPathSatisfying("$.[0].name", value -> value.assertThat().isEqualTo("Room 1"))
                    .hasPathSatisfying("$.[1].id", value -> value.assertThat().isEqualTo("room-2"))
                    .hasPathSatisfying("$.[1].name", value -> value.assertThat().isEqualTo("Room 2"));
        }

        @Test
        @DisplayName("with no authentication returns 401")
        void withNoAuthentication_returns401() {
            assertThat(mockMvc.get().uri("/api/chat/rooms"))
                    .hasStatus(UNAUTHORIZED);
        }
    }

    @Nested
    @DisplayName("GET /api/chat/rooms/{roomId}")
    class GetChatRoomTests {

        @Test
        @DisplayName("with valid id returns room")
        void withValidId_returnsRoom() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Test Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.getChatRoom("room-123")).thenReturn(room);

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/room-123")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.id", value -> value.assertThat().isEqualTo("room-123"))
                    .hasPathSatisfying("$.name", value -> value.assertThat().isEqualTo("Test Room"))
                    .hasPathSatisfying("$.type", value -> value.assertThat().isEqualTo("GROUP"));
        }

        @Test
        @DisplayName("with non-existing id returns 404")
        void withNonExistingId_returns404() {
            when(chatService.getChatRoom("non-existing")).thenThrow(ChatRoomNotFoundException.forId("non-existing"));

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/non-existing")
                    .with(playerJwt()))
                    .hasStatus(NOT_FOUND);
        }

        @Test
        @DisplayName("when not participant returns 403")
        void whenNotParticipant_returns403() {
            when(chatService.getChatRoom("room-123"))
                    .thenThrow(ChatAccessDeniedException.notParticipant(TEST_USER_ID, "room-123"));

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/room-123")
                    .with(playerJwt()))
                    .hasStatus(FORBIDDEN);
        }
    }

    @Nested
    @DisplayName("GET /api/chat/rooms/game/{gameSessionId}")
    class GetChatRoomByGameSessionTests {

        @Test
        @DisplayName("with valid session returns room")
        void withValidSession_returnsRoom() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-game-123"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "game-session-456",
                    Set.of(TEST_USER_ID, "player-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.getChatRoomByGameSession("game-session-456")).thenReturn(room);

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/game/game-session-456")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.id", value -> value.assertThat().isEqualTo("room-game-123"))
                    .hasPathSatisfying("$.gameSessionId", value -> value.assertThat().isEqualTo("game-session-456"))
                    .hasPathSatisfying("$.type", value -> value.assertThat().isEqualTo("GAME"));
        }

        @Test
        @DisplayName("with non-existing session returns 404")
        void withNonExistingSession_returns404() {
            when(chatService.getChatRoomByGameSession("non-existing-session"))
                    .thenThrow(ChatRoomNotFoundException.forGameSession("non-existing-session"));

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/game/non-existing-session")
                    .with(playerJwt()))
                    .hasStatus(NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("POST /api/chat/rooms/game")
    class CreateGameChatRoomTests {

        static Stream<Arguments> invalidGameChatRequests() {
            return Stream.of(
                    Arguments.of(new CreateGameChatRequest(null, "Chess", Set.of("p1", "p2")), "null gameSessionId"),
                    Arguments.of(new CreateGameChatRequest("", "Chess", Set.of("p1", "p2")), "empty gameSessionId"),
                    Arguments.of(new CreateGameChatRequest("session-1", null, Set.of("p1", "p2")), "null gameName"),
                    Arguments.of(new CreateGameChatRequest("session-1", "", Set.of("p1", "p2")), "empty gameName"),
                    Arguments.of(new CreateGameChatRequest("session-1", "Chess", null), "null playerIds"),
                    Arguments.of(new CreateGameChatRequest("session-1", "Chess", Set.of()), "empty playerIds")
            );
        }

        @Test
        @DisplayName("with valid request creates room")
        void withValidRequest_createsRoom() throws Exception {
            Set<String> playerIds = Set.of(TEST_USER_ID, "player-2");
            CreateGameChatRequest request = new CreateGameChatRequest("game-session-789", "Chess", playerIds);

            ChatRoom createdRoom = ChatRoom.reconstruct(
                    ChatRoomId.of("room-new"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "game-session-789",
                    playerIds,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.createGameChatRoom("game-session-789", "Chess", playerIds)).thenReturn(createdRoom);

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/game")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(CREATED)
                    .bodyJson()
                    .hasPathSatisfying("$.gameSessionId", value -> value.assertThat().isEqualTo("game-session-789"))
                    .hasPathSatisfying("$.type", value -> value.assertThat().isEqualTo("GAME"));
        }

        @Test
        @DisplayName("with single player returns no content")
        void withSinglePlayer_returnsNoContent() throws Exception {
            Set<String> singlePlayer = Set.of(TEST_USER_ID);
            CreateGameChatRequest request = new CreateGameChatRequest("game-session-789", "Solitaire", singlePlayer);

            when(chatService.createGameChatRoom("game-session-789", "Solitaire", singlePlayer)).thenReturn(null);

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/game")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(NO_CONTENT);
        }

        @ParameterizedTest(name = "with {1} returns 400")
        @MethodSource("invalidGameChatRequests")
        @DisplayName("with invalid request returns bad request")
        void withInvalidRequest_returnsBadRequest(CreateGameChatRequest request, String description) throws Exception {
            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/game")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("POST /api/chat/rooms/direct")
    class CreateDirectChatTests {

        @Test
        @DisplayName("with user id creates or gets room")
        void withUserId_createsOrGetsRoom() throws Exception {
            CreateDirectChatRequest request = new CreateDirectChatRequest("other-user-456", null);

            ChatRoom directRoom = ChatRoom.reconstruct(
                    ChatRoomId.of("direct-room-123"),
                    "Direct Chat",
                    ChatRoomType.DIRECT,
                    null,
                    Set.of(TEST_USER_ID, "other-user-456"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.getOrCreateDirectChatRoom("other-user-456")).thenReturn(directRoom);

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/direct")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.type", value -> value.assertThat().isEqualTo("DIRECT"));
        }
    }

    @Nested
    @DisplayName("POST /api/chat/rooms/group")
    class CreateGroupChatRoomTests {

        @Test
        @DisplayName("with valid request creates room")
        void withValidRequest_createsRoom() throws Exception {
            Set<String> participantIds = new HashSet<>(Set.of("user-2", "user-3"));
            CreateGroupChatRequest request = new CreateGroupChatRequest("Friend Group", participantIds);

            Set<String> allParticipants = new HashSet<>(participantIds);
            allParticipants.add(TEST_USER_ID);

            ChatRoom groupRoom = ChatRoom.reconstruct(
                    ChatRoomId.of("group-room-123"),
                    "Friend Group",
                    ChatRoomType.GROUP,
                    null,
                    allParticipants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.createGroupChatRoom(eq("Friend Group"), any())).thenReturn(groupRoom);

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/group")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(CREATED)
                    .bodyJson()
                    .hasPathSatisfying("$.name", value -> value.assertThat().isEqualTo("Friend Group"))
                    .hasPathSatisfying("$.type", value -> value.assertThat().isEqualTo("GROUP"));
        }
    }

    @Nested
    @DisplayName("POST /api/chat/rooms/{roomId}/messages")
    class SendMessageTests {

        @Test
        @DisplayName("with valid request creates message")
        void withValidRequest_createsMessage() throws Exception {
            SendMessageRequest request = new SendMessageRequest("Hello, world!");
            ChatMessage message = ChatMessage.reconstruct(
                    ChatMessageId.of("msg-123"),
                    ChatRoomId.of("room-123"),
                    TEST_USER_ID,
                    TEST_USERNAME,
                    "Hello, world!",
                    LocalDateTime.now(),
                    false,
                    null
            );

            when(chatService.sendMessage("room-123", "Hello, world!")).thenReturn(message);

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/room-123/messages")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(CREATED)
                    .bodyJson()
                    .hasPathSatisfying("$.senderId", value -> value.assertThat().isEqualTo(TEST_USER_ID))
                    .hasPathSatisfying("$.senderUsername", value -> value.assertThat().isEqualTo(TEST_USERNAME))
                    .hasPathSatisfying("$.content", value -> value.assertThat().isEqualTo("Hello, world!"));
        }

        @Test
        @DisplayName("with empty content returns bad request")
        void withEmptyContent_returnsBadRequest() throws Exception {
            SendMessageRequest request = new SendMessageRequest("");

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/room-123/messages")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(BAD_REQUEST);
        }

        @Test
        @DisplayName("to non-existing room returns 404")
        void toNonExistingRoom_returns404() throws Exception {
            SendMessageRequest request = new SendMessageRequest("Hello!");

            when(chatService.sendMessage(eq("non-existing"), anyString()))
                    .thenThrow(ChatRoomNotFoundException.forId("non-existing"));

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/non-existing/messages")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("GET /api/chat/rooms/{roomId}/messages")
    class GetMessagesTests {

        @Test
        @DisplayName("with valid room returns messages")
        void withValidRoom_returnsMessages() {
            ChatMessage msg1 = ChatMessage.reconstruct(
                    ChatMessageId.of("msg-1"),
                    ChatRoomId.of("room-123"),
                    TEST_USER_ID,
                    TEST_USERNAME,
                    "First message",
                    LocalDateTime.now().minusMinutes(5),
                    false,
                    null
            );

            ChatMessage msg2 = ChatMessage.reconstruct(
                    ChatMessageId.of("msg-2"),
                    ChatRoomId.of("room-123"),
                    "user-2",
                    "otheruser",
                    "Second message",
                    LocalDateTime.now(),
                    false,
                    null
            );

            when(chatService.getMessages("room-123", 50, 0)).thenReturn(List.of(msg1, msg2));

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/room-123/messages")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .hasPathSatisfying("$.[0].id", value -> value.assertThat().isEqualTo("msg-1"))
                    .hasPathSatisfying("$.[0].content", value -> value.assertThat().isEqualTo("First message"))
                    .hasPathSatisfying("$.[1].id", value -> value.assertThat().isEqualTo("msg-2"))
                    .hasPathSatisfying("$.[1].content", value -> value.assertThat().isEqualTo("Second message"));
        }

        @Test
        @DisplayName("with pagination uses limit and offset")
        void withPagination_usesLimitAndOffset() {
            when(chatService.getMessages("room-123", 10, 5)).thenReturn(List.of());

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/room-123/messages?limit=10&offset=5")
                    .with(playerJwt()))
                    .hasStatus(OK);
        }
    }

    @Nested
    @DisplayName("GET /api/chat/rooms/{roomId}/messages/count")
    class GetMessageCountTests {

        @Test
        @DisplayName("returns count")
        void returnsCount() {
            when(chatService.getMessageCount("room-123")).thenReturn(42L);

            assertThat(mockMvc.get()
                    .uri("/api/chat/rooms/room-123/messages/count")
                    .with(playerJwt()))
                    .hasStatus(OK)
                    .bodyJson()
                    .convertTo(Long.class)
                    .isEqualTo(42L);
        }
    }

    @Nested
    @DisplayName("POST /api/chat/rooms/{roomId}/leave")
    class LeaveChatRoomTests {

        @Test
        @DisplayName("with valid room returns no content")
        void withValidRoom_returnsNoContent() {
            doNothing().when(chatService).leaveChatRoom("room-123");

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/room-123/leave")
                    .with(playerJwt()))
                    .hasStatus(NO_CONTENT);
        }
    }

    @Nested
    @DisplayName("POST /api/chat/rooms/{roomId}/participants")
    class AddParticipantTests {

        @Test
        @DisplayName("to group room adds successfully")
        void toGroupRoom_addsSuccessfully() throws Exception {
            Set<String> participants = new HashSet<>(Set.of(TEST_USER_ID, "user-2", "new-user-id"));
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Group Room",
                    ChatRoomType.GROUP,
                    null,
                    participants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            AddParticipantRequest request = new AddParticipantRequest("new-user-id");

            when(chatService.addParticipant("room-123", "new-user-id")).thenReturn(room);

            assertThat(mockMvc.post()
                    .uri("/api/chat/rooms/room-123/participants")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .with(playerJwt()))
                    .hasStatus(OK);
        }
    }

    @Nested
    @DisplayName("DELETE /api/chat/rooms/{roomId}/participants/{userId}")
    class RemoveParticipantTests {

        @Test
        @DisplayName("from group room removes successfully")
        void fromGroupRoom_removesSuccessfully() {
            Set<String> participants = new HashSet<>(Set.of(TEST_USER_ID, "user-2"));
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Group Room",
                    ChatRoomType.GROUP,
                    null,
                    participants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatService.removeParticipant("room-123", "user-3")).thenReturn(room);

            assertThat(mockMvc.delete()
                    .uri("/api/chat/rooms/room-123/participants/user-3")
                    .with(playerJwt()))
                    .hasStatus(OK);
        }
    }
}
