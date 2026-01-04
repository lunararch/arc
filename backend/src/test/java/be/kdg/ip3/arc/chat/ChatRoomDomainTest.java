package be.kdg.ip3.arc.chat;

import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ChatRoom Domain")
class ChatRoomDomainTest {

    private ProfileId user1Id;
    private ProfileId user2Id;
    private ProfileId user3Id;

    @BeforeEach
    void setUp() {
        user1Id = aProfileId();
        user2Id = aProfileId();
        user3Id = aProfileId();
    }

    @Nested
    @DisplayName("When creating a direct chat room")
    class DirectChatRoomCreation {

        @Test
        @DisplayName("should create direct chat room between two users")
        void shouldCreateDirectChatRoomBetweenTwoUsers() {
            // When
            ChatRoom chatRoom = ChatRoom.forDirectMessage(user1Id, user2Id, "Direct Chat");

            // Then
            assertAll("direct chat room creation",
                    () -> assertNotNull(chatRoom.getId()),
                    () -> assertEquals("Direct Chat", chatRoom.getName()),
                    () -> assertEquals(ChatRoomType.DIRECT, chatRoom.getType()),
                    () -> assertNull(chatRoom.getGameSessionId()),
                    () -> assertEquals(2, chatRoom.getParticipantIds().size()),
                    () -> assertTrue(chatRoom.hasParticipant(user1Id)),
                    () -> assertTrue(chatRoom.hasParticipant(user2Id)),
                    () -> assertNotNull(chatRoom.getCreatedAt()),
                    () -> assertNotNull(chatRoom.getLastActivityAt()),
                    () -> assertTrue(chatRoom.isDirectChat()),
                    () -> assertFalse(chatRoom.isGameChat()),
                    () -> assertFalse(chatRoom.isGroupChat())
            );
        }

        @Test
        @DisplayName("should reject direct chat with more than two participants")
        void shouldRejectDirectChatWithMoreThanTwoParticipants() {
            // Given
            Set<ProfileId> participants = Set.of(user1Id, user2Id, user3Id);

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom("Chat", ChatRoomType.DIRECT, null, participants));
        }

        @Test
        @DisplayName("should reject direct chat with only one participant")
        void shouldRejectDirectChatWithOnlyOneParticipant() {
            // Given
            Set<ProfileId> participants = Set.of(user1Id);

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom("Chat", ChatRoomType.DIRECT, null, participants));
        }

        @Test
        @DisplayName("should reject adding participants to direct chat")
        void shouldRejectAddingParticipantsToDirectChat() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(user1Id, user2Id, "Direct Chat");

            // Then
            assertThrows(IllegalStateException.class, () ->
                    chatRoom.addParticipant(user3Id));
        }

        @Test
        @DisplayName("should reject removing participants from direct chat")
        void shouldRejectRemovingParticipantsFromDirectChat() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(user1Id, user2Id, "Direct Chat");

            // Then
            assertThrows(IllegalStateException.class, () ->
                    chatRoom.removeParticipant(user1Id));
        }
    }

    @Nested
    @DisplayName("When creating a game chat room")
    class GameChatRoomCreation {

        @Test
        @DisplayName("should create game chat room for game session")
        void shouldCreateGameChatRoomForGameSession() {
            // Given
            LobbyId gameSessionId = LobbyId.generate();
            Set<ProfileId> playerIds = Set.of(user1Id, user2Id);

            // When
            ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, "Chess", playerIds);

            // Then
            assertAll("game chat room creation",
                    () -> assertNotNull(chatRoom),
                    () -> assertNotNull(chatRoom.getId()),
                    () -> assertEquals("Chess Chat", chatRoom.getName()),
                    () -> assertEquals(ChatRoomType.GAME, chatRoom.getType()),
                    () -> assertEquals(gameSessionId, chatRoom.getGameSessionId()),
                    () -> assertEquals(2, chatRoom.getParticipantIds().size()),
                    () -> assertTrue(chatRoom.isGameChat())
            );
        }

        @Test
        @DisplayName("should return null for game chat with single human player")
        void shouldReturnNullForGameChatWithSingleHumanPlayer() {
            // Given
            LobbyId gameSessionId = LobbyId.generate();
            ProfileId aiPlayer = ProfileId.of("AI-123");
            Set<ProfileId> playerIds = Set.of(user1Id, aiPlayer);

            // When
            ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, "Chess vs AI", playerIds);

            // Then
            assertNull(chatRoom);
        }

        @Test
        @DisplayName("should filter out AI players from game chat")
        void shouldFilterOutAIPlayersFromGameChat() {
            // Given
            LobbyId gameSessionId = LobbyId.generate();
            ProfileId aiPlayer = ProfileId.of("AI-456");
            Set<ProfileId> playerIds = Set.of(user1Id, user2Id, aiPlayer);

            // When
            ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, "Chess", playerIds);

            // Then
            assertNotNull(chatRoom);
            assertEquals(2, chatRoom.getParticipantIds().size());
            assertFalse(chatRoom.hasParticipant(aiPlayer));
        }

        @Test
        @DisplayName("should reject game chat without game session ID")
        void shouldRejectGameChatWithoutGameSessionId() {
            // Given
            Set<ProfileId> participants = Set.of(user1Id, user2Id);

            // Then
            assertThrows(Exception.class, () ->
                    new ChatRoom("Game Chat", ChatRoomType.GAME, null, participants));
        }

        @Test
        @DisplayName("should allow leaving game chat")
        void shouldAllowLeavingGameChat() {
            // Given
            LobbyId gameSessionId = LobbyId.generate();
            Set<ProfileId> playerIds = new HashSet<>(Set.of(user1Id, user2Id));
            ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, "Chess", playerIds);

            // When
            chatRoom.leaveGameChat(user1Id);

            // Then
            assertEquals(1, chatRoom.getParticipantIds().size());
            assertFalse(chatRoom.hasParticipant(user1Id));
            assertTrue(chatRoom.hasParticipant(user2Id));
        }

        @Test
        @DisplayName("should reject regular remove on game chat")
        void shouldRejectRegularRemoveOnGameChat() {
            // Given
            LobbyId gameSessionId = LobbyId.generate();
            Set<ProfileId> playerIds = new HashSet<>(Set.of(user1Id, user2Id));
            ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, "Chess", playerIds);

            // Then
            assertThrows(IllegalStateException.class, () ->
                    chatRoom.removeParticipant(user1Id));
        }
    }

    @Nested
    @DisplayName("When creating a group chat room")
    class GroupChatRoomCreation {

        @Test
        @DisplayName("should create group chat room with multiple participants")
        void shouldCreateGroupChatRoomWithMultipleParticipants() {
            // Given
            Set<ProfileId> participants = Set.of(user1Id, user2Id, user3Id);

            // When
            ChatRoom chatRoom = ChatRoom.forGroup("Gaming Group", participants);

            // Then
            assertAll("group chat room creation",
                    () -> assertNotNull(chatRoom.getId()),
                    () -> assertEquals("Gaming Group", chatRoom.getName()),
                    () -> assertEquals(ChatRoomType.GROUP, chatRoom.getType()),
                    () -> assertNull(chatRoom.getGameSessionId()),
                    () -> assertEquals(3, chatRoom.getParticipantIds().size()),
                    () -> assertTrue(chatRoom.isGroupChat())
            );
        }

        @Test
        @DisplayName("should allow adding participants to group chat")
        void shouldAllowAddingParticipantsToGroupChat() {
            // Given
            Set<ProfileId> participants = new HashSet<>(Set.of(user1Id, user2Id));
            ChatRoom chatRoom = ChatRoom.forGroup("Gaming Group", participants);
            ProfileId newUser = aProfileId();

            // When
            chatRoom.addParticipant(newUser);

            // Then
            assertEquals(3, chatRoom.getParticipantIds().size());
            assertTrue(chatRoom.hasParticipant(newUser));
        }

        @Test
        @DisplayName("should allow removing participants from group chat")
        void shouldAllowRemovingParticipantsFromGroupChat() {
            // Given
            Set<ProfileId> participants = new HashSet<>(Set.of(user1Id, user2Id, user3Id));
            ChatRoom chatRoom = ChatRoom.forGroup("Gaming Group", participants);

            // When
            chatRoom.removeParticipant(user3Id);

            // Then
            assertEquals(2, chatRoom.getParticipantIds().size());
            assertFalse(chatRoom.hasParticipant(user3Id));
        }
    }

    @Nested
    @DisplayName("When validating chat room operations")
    class ChatRoomValidation {

        @Test
        @DisplayName("should reject null name")
        void shouldRejectNullName() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom(null, ChatRoomType.GROUP, null, Set.of(user1Id, user2Id)));
        }

        @Test
        @DisplayName("should reject blank name")
        void shouldRejectBlankName() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom("   ", ChatRoomType.GROUP, null, Set.of(user1Id, user2Id)));
        }

        @Test
        @DisplayName("should reject null chat room type")
        void shouldRejectNullChatRoomType() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom("Chat", null, null, Set.of(user1Id, user2Id)));
        }

        @Test
        @DisplayName("should reject null participants")
        void shouldRejectNullParticipants() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom("Chat", ChatRoomType.GROUP, null, null));
        }

        @Test
        @DisplayName("should reject empty participants")
        void shouldRejectEmptyParticipants() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatRoom("Chat", ChatRoomType.GROUP, null, Set.of()));
        }

        @Test
        @DisplayName("should reject adding null user ID")
        void shouldRejectAddingNullUserId() {
            // Given
            ChatRoom chatRoom = ChatRoom.forGroup("Group", Set.of(user1Id, user2Id));

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    chatRoom.addParticipant(ProfileId.of("")));
        }
    }

    @Nested
    @DisplayName("When checking chat room equality")
    class ChatRoomEquality {

        @Test
        @DisplayName("should be equal when IDs match")
        void shouldBeEqualWhenIdsMatch() {
            // Given
            ChatRoom chatRoom1 = ChatRoom.forDirectMessage(user1Id, user2Id, "Chat");
            ChatRoom chatRoom2 = ChatRoom.reconstruct(
                    chatRoom1.getId(),
                    chatRoom1.getName(),
                    chatRoom1.getType(),
                    chatRoom1.getGameSessionId(),
                    chatRoom1.getParticipantIds(),
                    chatRoom1.getCreatedAt(),
                    chatRoom1.getLastActivityAt()
            );

            // Then
            assertEquals(chatRoom1, chatRoom2);
            assertEquals(chatRoom1.hashCode(), chatRoom2.hashCode());
        }

        @Test
        @DisplayName("should not be equal when IDs differ")
        void shouldNotBeEqualWhenIdsDiffer() {
            // Given
            ChatRoom chatRoom1 = ChatRoom.forDirectMessage(user1Id, user2Id, "Chat");
            ChatRoom chatRoom2 = ChatRoom.forDirectMessage(user1Id, user2Id, "Chat");

            // Then
            assertNotEquals(chatRoom1, chatRoom2);
        }
    }
}
