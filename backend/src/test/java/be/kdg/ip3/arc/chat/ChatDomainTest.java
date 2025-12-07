package be.kdg.ip3.arc.chat;

import be.kdg.ip3.arc.chat.domain.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Chat Domain")
class ChatDomainTest {

    @Nested
    @DisplayName("ChatRoom creation")
    class ChatRoomCreationTests {

        @Test
        @DisplayName("game chat room with valid parameters creates successfully")
        void gameChatRoom_withValidParameters_createsSuccessfully() {
            Set<String> playerIds = Set.of("player-1", "player-2");

            ChatRoom chatRoom = ChatRoom.forGame("game-session-123", "Chess", playerIds);

            assertThat(chatRoom).isNotNull();
            assertThat(chatRoom.getId()).isNotNull();
            assertThat(chatRoom.getName()).isEqualTo("Chess Chat");
            assertThat(chatRoom.getType()).isEqualTo(ChatRoomType.GAME);
            assertThat(chatRoom.getGameSessionId()).isEqualTo("game-session-123");
            assertThat(chatRoom.getParticipantIds()).containsExactlyInAnyOrderElementsOf(playerIds);
            assertThat(chatRoom.isGameChat()).isTrue();
            assertThat(chatRoom.isDirectChat()).isFalse();
            assertThat(chatRoom.isGroupChat()).isFalse();
        }

        @Test
        @DisplayName("game chat room with single player returns null")
        void gameChatRoom_withSinglePlayer_returnsNull() {
            Set<String> singlePlayer = Set.of("player-1");

            ChatRoom chatRoom = ChatRoom.forGame("game-session-123", "Chess", singlePlayer);

            assertThat(chatRoom).isNull();
        }

        @Test
        @DisplayName("game chat room with AI players filters them out")
        void gameChatRoom_withAiPlayers_filtersThemOut() {
            Set<String> mixedPlayerIds = new HashSet<>(Set.of("player-1", "player-2", "ai-opponent"));

            ChatRoom chatRoom = ChatRoom.forGame("game-session-123", "Chess", mixedPlayerIds);

            assertThat(chatRoom).isNotNull();
            assertThat(chatRoom.getParticipantIds()).containsExactlyInAnyOrder("player-1", "player-2");
            assertThat(chatRoom.getParticipantIds()).doesNotContain("ai-opponent");
        }

        @Test
        @DisplayName("direct chat room with two users creates successfully")
        void directChatRoom_withTwoUsers_createsSuccessfully() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");

            assertThat(chatRoom).isNotNull();
            assertThat(chatRoom.getType()).isEqualTo(ChatRoomType.DIRECT);
            assertThat(chatRoom.getParticipantIds()).containsExactlyInAnyOrder("user-1", "user-2");
            assertThat(chatRoom.isDirectChat()).isTrue();
            assertThat(chatRoom.isGameChat()).isFalse();
            assertThat(chatRoom.isGroupChat()).isFalse();
            assertThat(chatRoom.getGameSessionId()).isNull();
        }

        @Test
        @DisplayName("group chat room with multiple users creates successfully")
        void groupChatRoom_withMultipleUsers_createsSuccessfully() {
            Set<String> participantIds = Set.of("user-1", "user-2", "user-3");

            ChatRoom chatRoom = ChatRoom.forGroup("Friend Group", participantIds);

            assertThat(chatRoom).isNotNull();
            assertThat(chatRoom.getType()).isEqualTo(ChatRoomType.GROUP);
            assertThat(chatRoom.getName()).isEqualTo("Friend Group");
            assertThat(chatRoom.getParticipantIds()).containsExactlyInAnyOrderElementsOf(participantIds);
            assertThat(chatRoom.isGroupChat()).isTrue();
        }
    }

    @Nested
    @DisplayName("ChatRoom participant checks")
    class ChatRoomParticipantChecksTests {

        @Test
        @DisplayName("hasParticipant returns true for participant")
        void hasParticipant_returnsTrueForParticipant() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");

            assertThat(chatRoom.hasParticipant("user-1")).isTrue();
            assertThat(chatRoom.hasParticipant("user-2")).isTrue();
        }

        @Test
        @DisplayName("hasParticipant returns false for non-participant")
        void hasParticipant_returnsFalseForNonParticipant() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");

            assertThat(chatRoom.hasParticipant("user-3")).isFalse();
        }

        @Test
        @DisplayName("getParticipantIds returns unmodifiable set")
        void getParticipantIds_returnsUnmodifiableSet() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");
            Set<String> participantIds = chatRoom.getParticipantIds();

            assertThatThrownBy(() -> participantIds.add("user-3"))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("ChatRoom participant management")
    class ChatRoomParticipantManagementTests {

        @Test
        @DisplayName("addParticipant to group chat adds successfully")
        void addParticipant_toGroupChat_addsSuccessfully() {
            Set<String> initialParticipants = new HashSet<>(Set.of("user-1", "user-2"));
            ChatRoom chatRoom = ChatRoom.forGroup("Group", initialParticipants);

            chatRoom.addParticipant("user-3");

            assertThat(chatRoom.getParticipantIds()).contains("user-3");
        }

        @Test
        @DisplayName("addParticipant to direct chat throws exception")
        void addParticipant_toDirectChat_throwsException() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");

            assertThatThrownBy(() -> chatRoom.addParticipant("user-3"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot add participants to a DIRECT chat room");
        }

        @Test
        @DisplayName("addParticipant to game chat throws exception")
        void addParticipant_toGameChat_throwsException() {
            ChatRoom chatRoom = ChatRoom.forGame("game-123", "Chess", Set.of("player-1", "player-2"));

            assertThatThrownBy(() -> chatRoom.addParticipant("player-3"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot add participants to a GAME chat room directly");
        }

        @Test
        @DisplayName("removeParticipant from group chat removes successfully")
        void removeParticipant_fromGroupChat_removesSuccessfully() {
            Set<String> initialParticipants = new HashSet<>(Set.of("user-1", "user-2", "user-3"));
            ChatRoom chatRoom = ChatRoom.forGroup("Group", initialParticipants);

            chatRoom.removeParticipant("user-3");

            assertThat(chatRoom.getParticipantIds()).doesNotContain("user-3");
        }

        @Test
        @DisplayName("removeParticipant from direct chat throws exception")
        void removeParticipant_fromDirectChat_throwsException() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");

            assertThatThrownBy(() -> chatRoom.removeParticipant("user-1"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot remove participants from a DIRECT chat room");
        }

        @Test
        @DisplayName("removeParticipant from game chat throws exception with hint")
        void removeParticipant_fromGameChat_throwsExceptionWithHint() {
            ChatRoom chatRoom = ChatRoom.forGame("game-123", "Chess", Set.of("player-1", "player-2"));

            assertThatThrownBy(() -> chatRoom.removeParticipant("player-1"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot remove participants from a GAME chat room directly")
                    .hasMessageContaining("use leaveGameChat instead");
        }

        @Test
        @DisplayName("leaveGameChat from game chat removes participant")
        void leaveGameChat_fromGameChat_removesParticipant() {
            Set<String> players = new HashSet<>(Set.of("player-1", "player-2"));
            ChatRoom chatRoom = ChatRoom.forGame("game-123", "Chess", players);

            chatRoom.leaveGameChat("player-1");

            assertThat(chatRoom.getParticipantIds()).doesNotContain("player-1");
            assertThat(chatRoom.getParticipantIds()).contains("player-2");
        }

        @Test
        @DisplayName("leaveGameChat from non-game chat throws exception")
        void leaveGameChat_fromNonGameChat_throwsException() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");

            assertThatThrownBy(() -> chatRoom.leaveGameChat("user-1"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("leaveGameChat can only be used on GAME chat rooms");
        }
    }

    @Nested
    @DisplayName("ChatRoom activity")
    class ChatRoomActivityTests {

        @Test
        @DisplayName("updateLastActivity updates timestamp")
        void updateLastActivity_updatesTimestamp() {
            ChatRoom chatRoom = ChatRoom.forDirectMessage("user-1", "user-2", "Direct Chat");
            LocalDateTime oldActivity = chatRoom.getLastActivityAt();

            chatRoom.updateLastActivity();

            assertThat(chatRoom.getLastActivityAt()).isAfterOrEqualTo(oldActivity);
        }
    }

    @Nested
    @DisplayName("ChatRoom equality")
    class ChatRoomEqualityTests {

        @Test
        @DisplayName("equality based on id")
        void equality_basedOnId() {
            ChatRoom room1 = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Room 1",
                    ChatRoomType.GROUP,
                    null,
                    Set.of("user-1"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            ChatRoom room2 = ChatRoom.reconstruct(
                    ChatRoomId.of("room-123"),
                    "Different Name",
                    ChatRoomType.DIRECT,
                    null,
                    Set.of("user-1", "user-2"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            ChatRoom room3 = ChatRoom.reconstruct(
                    ChatRoomId.of("room-456"),
                    "Room 1",
                    ChatRoomType.GROUP,
                    null,
                    Set.of("user-1"),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            assertThat(room1).isEqualTo(room2);
            assertThat(room1).isNotEqualTo(room3);
        }
    }

    @Nested
    @DisplayName("ChatMessage creation")
    class ChatMessageCreationTests {

        @Test
        @DisplayName("with valid parameters creates successfully")
        void withValidParameters_createsSuccessfully() {
            ChatRoomId chatRoomId = ChatRoomId.of("room-123");

            ChatMessage message = new ChatMessage(chatRoomId, "sender-123", "testuser", "Hello, world!");

            assertThat(message.getId()).isNotNull();
            assertThat(message.getChatRoomId()).isEqualTo(chatRoomId);
            assertThat(message.getSenderId()).isEqualTo("sender-123");
            assertThat(message.getSenderUsername()).isEqualTo("testuser");
            assertThat(message.getContent()).isEqualTo("Hello, world!");
            assertThat(message.getSentAt()).isNotNull();
            assertThat(message.isEdited()).isFalse();
            assertThat(message.getEditedAt()).isNull();
        }

        @Test
        @DisplayName("with null chatRoomId throws exception")
        void withNullChatRoomId_throwsException() {
            assertThatThrownBy(() -> new ChatMessage(null, "sender-123", "testuser", "Hello"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("ChatRoomId cannot be null");
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("with invalid senderId throws exception")
        void withInvalidSenderId_throwsException(String senderId) {
            ChatRoomId chatRoomId = ChatRoomId.of("room-123");

            assertThatThrownBy(() -> new ChatMessage(chatRoomId, senderId, "testuser", "Hello"))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("with invalid senderUsername throws exception")
        void withInvalidSenderUsername_throwsException(String senderUsername) {
            ChatRoomId chatRoomId = ChatRoomId.of("room-123");

            assertThatThrownBy(() -> new ChatMessage(chatRoomId, "sender-123", senderUsername, "Hello"))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("with invalid content throws exception")
        void withInvalidContent_throwsException(String content) {
            ChatRoomId chatRoomId = ChatRoomId.of("room-123");

            assertThatThrownBy(() -> new ChatMessage(chatRoomId, "sender-123", "testuser", content))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("ChatMessage sender checks")
    class ChatMessageSenderChecksTests {

        @Test
        @DisplayName("isSentBy returns true for sender")
        void isSentBy_returnsTrueForSender() {
            ChatMessage message = new ChatMessage(
                    ChatRoomId.of("room-123"), "sender-123", "testuser", "Hello"
            );

            assertThat(message.isSentBy("sender-123")).isTrue();
        }

        @Test
        @DisplayName("isSentBy returns false for other user")
        void isSentBy_returnsFalseForOtherUser() {
            ChatMessage message = new ChatMessage(
                    ChatRoomId.of("room-123"), "sender-123", "testuser", "Hello"
            );

            assertThat(message.isSentBy("other-user")).isFalse();
        }
    }

    @Nested
    @DisplayName("ChatMessage equality")
    class ChatMessageEqualityTests {

        @Test
        @DisplayName("equality based on id")
        void equality_basedOnId() {
            ChatRoomId chatRoomId = ChatRoomId.of("room-123");
            ChatMessageId messageId = ChatMessageId.of("msg-123");

            ChatMessage message1 = ChatMessage.reconstruct(
                    messageId,
                    chatRoomId,
                    "sender-1",
                    "user1",
                    "Content 1",
                    LocalDateTime.now(),
                    false,
                    null
            );

            ChatMessage message2 = ChatMessage.reconstruct(
                    messageId,
                    chatRoomId,
                    "sender-2",
                    "user2",
                    "Different Content",
                    LocalDateTime.now(),
                    true,
                    LocalDateTime.now()
            );

            ChatMessage message3 = ChatMessage.reconstruct(
                    ChatMessageId.of("msg-456"),
                    chatRoomId,
                    "sender-1",
                    "user1",
                    "Content 1",
                    LocalDateTime.now(),
                    false,
                    null
            );

            assertThat(message1).isEqualTo(message2);
            assertThat(message1).isNotEqualTo(message3);
        }
    }

    @Nested
    @DisplayName("ChatRoomId")
    class ChatRoomIdTests {

        @Test
        @DisplayName("generate creates unique id")
        void generate_createsUniqueId() {
            ChatRoomId id1 = ChatRoomId.generate();
            ChatRoomId id2 = ChatRoomId.generate();

            assertThat(id1).isNotEqualTo(id2);
            assertThat(id1.id()).startsWith("chatroom-");
        }

        @Test
        @DisplayName("of creates id from string")
        void of_createsIdFromString() {
            ChatRoomId id = ChatRoomId.of("room-123");

            assertThat(id.id()).isEqualTo("room-123");
        }

        @Test
        @DisplayName("with null throws exception")
        void withNull_throwsException() {
            assertThatThrownBy(() -> ChatRoomId.of(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("with empty throws exception")
        void withEmpty_throwsException(String value) {
            assertThatThrownBy(() -> ChatRoomId.of(value))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("equality works correctly")
        void equality_worksCorrectly() {
            ChatRoomId id1 = ChatRoomId.of("room-123");
            ChatRoomId id2 = ChatRoomId.of("room-123");
            ChatRoomId id3 = ChatRoomId.of("room-456");

            assertThat(id1).isEqualTo(id2);
            assertThat(id1).isNotEqualTo(id3);
            assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
        }
    }

    @Nested
    @DisplayName("ChatMessageId")
    class ChatMessageIdTests {

        @Test
        @DisplayName("generate creates unique id")
        void generate_createsUniqueId() {
            ChatMessageId id1 = ChatMessageId.generate();
            ChatMessageId id2 = ChatMessageId.generate();

            assertThat(id1).isNotEqualTo(id2);
            assertThat(id1.id()).startsWith("msg-");
        }

        @Test
        @DisplayName("of creates id from string")
        void of_createsIdFromString() {
            ChatMessageId id = ChatMessageId.of("msg-123");

            assertThat(id.id()).isEqualTo("msg-123");
        }

        @Test
        @DisplayName("with null throws exception")
        void withNull_throwsException() {
            assertThatThrownBy(() -> ChatMessageId.of(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("equality works correctly")
        void equality_worksCorrectly() {
            ChatMessageId id1 = ChatMessageId.of("msg-123");
            ChatMessageId id2 = ChatMessageId.of("msg-123");
            ChatMessageId id3 = ChatMessageId.of("msg-456");

            assertThat(id1).isEqualTo(id2);
            assertThat(id1).isNotEqualTo(id3);
            assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
        }
    }
}
