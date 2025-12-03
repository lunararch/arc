package be.kdg.ip3.arc.chat;

import be.kdg.ip3.arc.chat.application.ChatService;
import be.kdg.ip3.arc.chat.domain.*;
import be.kdg.ip3.arc.chat.exceptions.ChatAccessDeniedException;
import be.kdg.ip3.arc.chat.exceptions.ChatRoomNotFoundException;
import be.kdg.ip3.arc.profile.application.ProfileService;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.domain.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChatServiceSociableTest {

    private static final String TEST_USER_ID = "test-user-123";
    private static final String TEST_USERNAME = "testuser";
    @Mock
    private ChatRoomRepository chatRoomRepository;
    @Mock
    private ChatMessageRepository chatMessageRepository;
    @Mock
    private ProfileService profileService;
    private ChatService chatService;
    @Captor
    private ArgumentCaptor<ChatRoom> chatRoomCaptor;

    @Captor
    private ArgumentCaptor<ChatMessage> chatMessageCaptor;

    @BeforeEach
    void setUp() {
        chatService = new ChatService(chatRoomRepository, chatMessageRepository, profileService);
        setupSecurityContext();
    }

    private void setupSecurityContext() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(TEST_USER_ID)
                .claim("preferred_username", TEST_USERNAME)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(jwt);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    class CreateGameChatRoomTests {

        @Test
        void createGameChatRoom_withValidPlayers_createsChatRoom() {
            Set<String> playerIds = new HashSet<>(Set.of("player-1", "player-2"));

            when(chatRoomRepository.findByGameSessionId("game-123")).thenReturn(Optional.empty());
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.createGameChatRoom("game-123", "Chess", playerIds);

            assertThat(result).isNotNull();
            assertThat(result.getType()).isEqualTo(ChatRoomType.GAME);
            assertThat(result.getGameSessionId()).isEqualTo("game-123");
            assertThat(result.getName()).isEqualTo("Chess Chat");
            assertThat(result.getParticipantIds()).containsExactlyInAnyOrder("player-1", "player-2");

            verify(chatRoomRepository).save(chatRoomCaptor.capture());
            assertThat(chatRoomCaptor.getValue().getType()).isEqualTo(ChatRoomType.GAME);
        }

        @Test
        void createGameChatRoom_withExistingRoom_returnsExistingRoom() {
            Set<String> playerIds = Set.of("player-1", "player-2");
            ChatRoom existingRoom = ChatRoom.forGame("game-123", "Chess", playerIds);

            when(chatRoomRepository.findByGameSessionId("game-123")).thenReturn(Optional.of(existingRoom));

            ChatRoom result = chatService.createGameChatRoom("game-123", "Chess", playerIds);

            assertThat(result).isEqualTo(existingRoom);
            verify(chatRoomRepository, never()).save(any());
        }

        @Test
        void createGameChatRoom_withSinglePlayer_returnsNull() {
            Set<String> singlePlayer = Set.of("player-1");

            when(chatRoomRepository.findByGameSessionId("game-123")).thenReturn(Optional.empty());

            ChatRoom result = chatService.createGameChatRoom("game-123", "Solitaire", singlePlayer);

            assertThat(result).isNull();
            verify(chatRoomRepository, never()).save(any());
        }

        @Test
        void createGameChatRoom_filtersAiOpponents() {
            Set<String> playerIds = new HashSet<>(Set.of("player-1", "player-2", "ai-opponent"));

            when(chatRoomRepository.findByGameSessionId("game-123")).thenReturn(Optional.empty());
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.createGameChatRoom("game-123", "Chess", playerIds);

            assertThat(result).isNotNull();
            assertThat(result.getParticipantIds()).containsExactlyInAnyOrder("player-1", "player-2");
            assertThat(result.getParticipantIds()).doesNotContain("ai-opponent");
        }
    }

    @Nested
    class DirectChatTests {

        @Test
        void getOrCreateDirectChatRoom_withExistingRoom_returnsExisting() {
            String otherUserId = "other-user-456";
            ChatRoom existingRoom = ChatRoom.forDirectMessage(TEST_USER_ID, otherUserId, "Direct Chat");

            when(chatRoomRepository.findDirectChatBetween(TEST_USER_ID, otherUserId))
                    .thenReturn(Optional.of(existingRoom));

            ChatRoom result = chatService.getOrCreateDirectChatRoom(otherUserId);

            assertThat(result).isEqualTo(existingRoom);
            verify(chatRoomRepository, never()).save(any());
        }

        @Test
        void getOrCreateDirectChatRoom_withNoExistingRoom_createsNew() {
            String otherUserId = "other-user-456";

            when(chatRoomRepository.findDirectChatBetween(TEST_USER_ID, otherUserId))
                    .thenReturn(Optional.empty());
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.getOrCreateDirectChatRoom(otherUserId);

            assertThat(result).isNotNull();
            assertThat(result.getType()).isEqualTo(ChatRoomType.DIRECT);
            assertThat(result.getParticipantIds()).containsExactlyInAnyOrder(TEST_USER_ID, otherUserId);

            verify(chatRoomRepository).save(any(ChatRoom.class));
        }

        @Test
        void getOrCreateDirectChatRoomByUsername_findsProfileAndCreatesRoom() {
            String otherUsername = "otheruser";
            String otherUserId = "other-user-456";
            Profile otherProfile = new Profile(
                    ProfileId.of("profile-123"),
                    otherUserId,
                    otherUsername,
                    "other@test.com",
                    "Other User",
                    null, null, null, null,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(profileService.getProfileByUsername(otherUsername)).thenReturn(otherProfile);
            when(chatRoomRepository.findDirectChatBetween(TEST_USER_ID, otherUserId))
                    .thenReturn(Optional.empty());
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.getOrCreateDirectChatRoomByUsername(otherUsername);

            assertThat(result).isNotNull();
            assertThat(result.getType()).isEqualTo(ChatRoomType.DIRECT);
            verify(profileService).getProfileByUsername(otherUsername);
        }
    }

    @Nested
    class GroupChatTests {

        @Test
        void createGroupChatRoom_addsCurrentUserAndCreates() {
            Set<String> participantIds = new HashSet<>(Set.of("user-2", "user-3"));

            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.createGroupChatRoom("Friend Group", participantIds);

            assertThat(result).isNotNull();
            assertThat(result.getType()).isEqualTo(ChatRoomType.GROUP);
            assertThat(result.getName()).isEqualTo("Friend Group");
            assertThat(result.getParticipantIds()).contains(TEST_USER_ID, "user-2", "user-3");
        }
    }

    @Nested
    class GetChatRoomTests {

        @Test
        void getChatRoom_withValidParticipant_returnsRoom() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Test Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));

            ChatRoom result = chatService.getChatRoom("room-123");

            assertThat(result).isEqualTo(room);
        }

        @Test
        void getChatRoom_withNonExistingId_throwsException() {
            when(chatRoomRepository.findById(any())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> chatService.getChatRoom("non-existing"))
                    .isInstanceOf(ChatRoomNotFoundException.class);
        }

        @Test
        void getChatRoom_whenNotParticipant_throwsAccessDenied() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Other Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of("other-user-1", "other-user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));

            assertThatThrownBy(() -> chatService.getChatRoom("room-123"))
                    .isInstanceOf(ChatAccessDeniedException.class);
        }

        @Test
        void getChatRoomByGameSession_withValidSession_returnsRoom() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "game-session-456",
                    Set.of(TEST_USER_ID, "player-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findByGameSessionId("game-session-456")).thenReturn(Optional.of(room));

            ChatRoom result = chatService.getChatRoomByGameSession("game-session-456");

            assertThat(result).isEqualTo(room);
            assertThat(result.getGameSessionId()).isEqualTo("game-session-456");
        }

        @Test
        void getCurrentUserChatRooms_returnsAllRoomsForUser() {
            ChatRoom room1 = ChatRoom.forDirectMessage(TEST_USER_ID, "user-2", "Direct Chat");
            ChatRoom room2 = ChatRoom.forGroup("Group", Set.of(TEST_USER_ID, "user-2", "user-3"));

            when(chatRoomRepository.findByParticipantId(TEST_USER_ID)).thenReturn(List.of(room1, room2));

            List<ChatRoom> result = chatService.getCurrentUserChatRooms();

            assertThat(result).hasSize(2);
            assertThat(result).containsExactly(room1, room2);
        }
    }

    @Nested
    class ParticipantManagementTests {

        @Test
        void addParticipant_toGroupRoom_addsSuccessfully() {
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

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.addParticipant("room-123", "new-user");

            assertThat(result.getParticipantIds()).contains("new-user");
            verify(chatRoomRepository).save(room);
        }

        @Test
        void addParticipant_whenNotParticipant_throwsAccessDenied() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Other Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of("other-user-1", "other-user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));

            assertThatThrownBy(() -> chatService.addParticipant("room-123", "new-user"))
                    .isInstanceOf(ChatAccessDeniedException.class);
        }

        @Test
        void removeParticipant_fromGroupRoom_removesSuccessfully() {
            Set<String> participants = new HashSet<>(Set.of(TEST_USER_ID, "user-2", "user-to-remove"));
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Group Room",
                    ChatRoomType.GROUP,
                    null,
                    participants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            ChatRoom result = chatService.removeParticipant("room-123", "user-to-remove");

            assertThat(result.getParticipantIds()).doesNotContain("user-to-remove");
        }
    }

    @Nested
    class LeaveChatRoomTests {

        @Test
        void leaveChatRoom_fromGroupRoom_removesParticipant() {
            Set<String> participants = new HashSet<>(Set.of(TEST_USER_ID, "user-2", "user-3"));
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Group Room",
                    ChatRoomType.GROUP,
                    null,
                    participants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            chatService.leaveChatRoom("room-123");

            verify(chatRoomRepository).save(chatRoomCaptor.capture());
            assertThat(chatRoomCaptor.getValue().getParticipantIds()).doesNotContain(TEST_USER_ID);
        }

        @Test
        void leaveChatRoom_whenLastParticipant_deletesRoom() {
            Set<String> participants = new HashSet<>(Set.of(TEST_USER_ID));
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Group Room",
                    ChatRoomType.GROUP,
                    null,
                    participants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));

            chatService.leaveChatRoom("room-123");

            verify(chatMessageRepository).deleteAllByChatRoomId(ChatRoomId.of("room-123"));
            verify(chatRoomRepository).delete(room);
        }

        @Test
        void leaveChatRoom_fromGameRoom_usesLeaveGameChat() {
            Set<String> participants = new HashSet<>(Set.of(TEST_USER_ID, "player-2"));
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "game-123",
                    participants,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatMessageRepository.countByChatRoomId(any())).thenReturn(5L);
            when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(inv -> inv.getArgument(0));

            chatService.leaveChatRoom("room-123");

            verify(chatRoomRepository).save(chatRoomCaptor.capture());
            assertThat(chatRoomCaptor.getValue().getParticipantIds()).doesNotContain(TEST_USER_ID);
        }
    }

    @Nested
    class MessageTests {

        @Test
        void sendMessage_withValidRoom_createsMessage() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Test Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(inv -> inv.getArgument(0));
            when(chatRoomRepository.save(any(ChatRoom.class))).thenReturn(room);

            ChatMessage result = chatService.sendMessage("room-123", "Hello, world!");

            assertThat(result).isNotNull();
            assertThat(result.getSenderId()).isEqualTo(TEST_USER_ID);
            assertThat(result.getSenderUsername()).isEqualTo(TEST_USERNAME);
            assertThat(result.getContent()).isEqualTo("Hello, world!");

            verify(chatMessageRepository).save(chatMessageCaptor.capture());
            assertThat(chatMessageCaptor.getValue().getContent()).isEqualTo("Hello, world!");

            verify(chatRoomRepository).save(room);
        }

        @Test
        void sendMessage_toNonExistingRoom_throwsException() {
            when(chatRoomRepository.findById(any())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> chatService.sendMessage("non-existing", "Hello"))
                    .isInstanceOf(ChatRoomNotFoundException.class);
        }

        @Test
        void sendMessage_whenNotParticipant_throwsAccessDenied() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Other Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of("other-user-1", "other-user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));

            assertThatThrownBy(() -> chatService.sendMessage("room-123", "Hello"))
                    .isInstanceOf(ChatAccessDeniedException.class);
        }

        @Test
        void getMessages_withValidRoom_returnsMessages() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Test Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            ChatMessage msg1 = new ChatMessage(ChatRoomId.of("room-123"), TEST_USER_ID, TEST_USERNAME, "Message 1");
            ChatMessage msg2 = new ChatMessage(ChatRoomId.of("room-123"), "user-2", "user2", "Message 2");

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatMessageRepository.findByChatRoomIdWithPagination(ChatRoomId.of("room-123"), 50, 0))
                    .thenReturn(List.of(msg1, msg2));

            List<ChatMessage> result = chatService.getMessages("room-123", 50, 0);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getContent()).isEqualTo("Message 1");
            assertThat(result.get(1).getContent()).isEqualTo("Message 2");
        }

        @Test
        void getMessagesSince_returnsMessagesAfterTimestamp() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Test Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            LocalDateTime since = LocalDateTime.now().minusHours(1);
            ChatMessage msg = new ChatMessage(ChatRoomId.of("room-123"), TEST_USER_ID, TEST_USERNAME, "Recent message");

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatMessageRepository.findByChatRoomIdAfter(ChatRoomId.of("room-123"), since))
                    .thenReturn(List.of(msg));

            List<ChatMessage> result = chatService.getMessagesSince("room-123", since);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getContent()).isEqualTo("Recent message");
        }

        @Test
        void getMessageCount_returnsCorrectCount() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Test Room",
                    ChatRoomType.GROUP,
                    null,
                    Set.of(TEST_USER_ID, "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findById(ChatRoomId.of("room-123"))).thenReturn(Optional.of(room));
            when(chatMessageRepository.countByChatRoomId(ChatRoomId.of("room-123"))).thenReturn(42L);

            long result = chatService.getMessageCount("room-123");

            assertThat(result).isEqualTo(42L);
        }
    }

    @Nested
    class CleanupTests {

        @Test
        void cleanupEmptyGameChatRoom_withEmptyRoom_deletesRoom() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "game-session-456",
                    Set.of("player-1", "player-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findByGameSessionId("game-session-456")).thenReturn(Optional.of(room));
            when(chatMessageRepository.countByChatRoomId(room.getId())).thenReturn(0L);

            chatService.cleanupEmptyGameChatRoom("game-session-456");

            verify(chatRoomRepository).delete(room);
        }

        @Test
        void cleanupEmptyGameChatRoom_withMessages_doesNotDelete() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "game-session-456",
                    Set.of("player-1", "player-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findByGameSessionId("game-session-456")).thenReturn(Optional.of(room));
            when(chatMessageRepository.countByChatRoomId(room.getId())).thenReturn(5L);

            chatService.cleanupEmptyGameChatRoom("game-session-456");

            verify(chatRoomRepository, never()).delete(any());
        }

        @Test
        void cleanupEmptyGameChatRoom_triesLobbyPrefixIfNotFound() {
            ChatRoom room = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Chess Chat",
                    ChatRoomType.GAME,
                    "lobby-game-456",
                    Set.of("player-1", "player-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            when(chatRoomRepository.findByGameSessionId("game-456")).thenReturn(Optional.empty());
            when(chatRoomRepository.findByGameSessionId("lobby-game-456")).thenReturn(Optional.of(room));
            when(chatMessageRepository.countByChatRoomId(room.getId())).thenReturn(0L);

            chatService.cleanupEmptyGameChatRoom("game-456");

            verify(chatRoomRepository).delete(room);
        }
    }
}
