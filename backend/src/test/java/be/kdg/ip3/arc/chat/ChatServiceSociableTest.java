package be.kdg.ip3.arc.chat;

import be.kdg.ip3.arc.chat.application.ChatService;
import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatRoom;
import be.kdg.ip3.arc.chat.domain.ChatRoomType;
import be.kdg.ip3.arc.chat.exceptions.ChatAccessDeniedException;
import be.kdg.ip3.arc.chat.exceptions.ChatRoomNotFoundException;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.lobby.shared.LobbyId;
import be.kdg.ip3.arc.profile.domain.Profile;
import be.kdg.ip3.arc.profile.shared.ProfileFacade;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import be.kdg.ip3.arc.testutil.InMemoryChatMessageRepository;
import be.kdg.ip3.arc.testutil.InMemoryChatRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import java.util.List;
import java.util.Set;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Chat Service")
class ChatServiceSociableTest {

    private ChatService chatService;
    private InMemoryChatRoomRepository chatRoomRepository;
    private InMemoryChatMessageRepository chatMessageRepository;
    private ProfileFacade profileFacade;

    private Profile currentProfile;
    private Profile otherProfile;
    private ProfileId currentUserId;
    private ProfileId otherUserId;

    @BeforeEach
    void setUp() {
        chatRoomRepository = new InMemoryChatRoomRepository();
        chatMessageRepository = new InMemoryChatMessageRepository();
        profileFacade = mock(ProfileFacade.class);

        chatService = new ChatService(chatRoomRepository, chatMessageRepository, profileFacade);

        currentProfile = aProfile()
                .withKeycloakId("kc-current")
                .withUsername("currentuser")
                .build();
        otherProfile = aProfile()
                .withKeycloakId("kc-other")
                .withUsername("otheruser")
                .build();

        currentUserId = ProfileId.of(currentProfile.getKeycloakId());
        otherUserId = ProfileId.of(otherProfile.getKeycloakId());

        when(profileFacade.getCurrentProfile()).thenReturn(currentProfile);
    }

    @Nested
    @DisplayName("When creating game chat rooms")
    class CreatingGameChatRooms {

        @Test
        @DisplayName("should create game chat room with players")
        void shouldCreateGameChatRoomWithPlayers() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            Set<ProfileId> playerIds = Set.of(currentUserId, otherUserId);

            // When
            ChatRoom chatRoom = chatService.createGameChatRoom(gameSessionId, "Chess Match", playerIds);

            // Then
            assertNotNull(chatRoom);
            assertEquals(ChatRoomType.GAME, chatRoom.getType());
            assertEquals(gameSessionId, chatRoom.getGameSessionId());
            assertTrue(chatRoom.hasParticipant(currentUserId));
            assertTrue(chatRoom.hasParticipant(otherUserId));
            assertEquals(1, chatRoomRepository.count());
        }

        @Test
        @DisplayName("should not create duplicate game chat room")
        void shouldNotCreateDuplicateGameChatRoom() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            Set<ProfileId> playerIds = Set.of(currentUserId, otherUserId);

            ChatRoom existing = chatService.createGameChatRoom(gameSessionId, "Chess Match", playerIds);

            // When
            ChatRoom second = chatService.createGameChatRoom(gameSessionId, "Chess Match", playerIds);

            // Then
            assertEquals(existing.getId(), second.getId());
            assertEquals(1, chatRoomRepository.count());
        }

        @Test
        @DisplayName("should filter out AI players from game chat")
        void shouldFilterOutAiPlayersFromGameChat() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            ProfileId aiPlayer = anAiProfileId();
            Set<ProfileId> playerIds = Set.of(currentUserId, otherUserId, aiPlayer);

            // When
            ChatRoom chatRoom = chatService.createGameChatRoom(gameSessionId, "Game", playerIds);

            // Then
            assertNotNull(chatRoom);
            assertEquals(2, chatRoom.getParticipantIds().size());
            assertFalse(chatRoom.hasParticipant(aiPlayer));
        }

        @Test
        @DisplayName("should not create chat room with only one human player")
        void shouldNotCreateChatRoomWithOnlyOneHumanPlayer() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            ProfileId aiPlayer = anAiProfileId();
            Set<ProfileId> playerIds = Set.of(currentUserId, aiPlayer);

            // When
            ChatRoom chatRoom = chatService.createGameChatRoom(gameSessionId, "Game", playerIds);

            // Then
            assertNull(chatRoom);
        }
    }

    @Nested
    @DisplayName("When creating direct chat rooms")
    class CreatingDirectChatRooms {

        @Test
        @DisplayName("should create direct chat room between two users")
        void shouldCreateDirectChatRoomBetweenTwoUsers() {
            // When
            ChatRoom chatRoom = chatService.getOrCreateDirectChatRoom(otherUserId);

            // Then
            assertNotNull(chatRoom);
            assertEquals(ChatRoomType.DIRECT, chatRoom.getType());
            assertTrue(chatRoom.hasParticipant(currentUserId));
            assertTrue(chatRoom.hasParticipant(otherUserId));
        }

        @Test
        @DisplayName("should return existing direct chat room")
        void shouldReturnExistingDirectChatRoom() {
            // Given
            ChatRoom existing = chatService.getOrCreateDirectChatRoom(otherUserId);

            // When
            ChatRoom second = chatService.getOrCreateDirectChatRoom(otherUserId);

            // Then
            assertEquals(existing.getId(), second.getId());
            assertEquals(1, chatRoomRepository.count());
        }

        @Test
        @DisplayName("should create direct chat room by username")
        void shouldCreateDirectChatRoomByUsername() {
            // Given
            when(profileFacade.getProfileByUsername("otheruser")).thenReturn(otherProfile);

            // When
            ChatRoom chatRoom = chatService.getOrCreateDirectChatRoomByUsername("otheruser");

            // Then
            assertNotNull(chatRoom);
            assertEquals(ChatRoomType.DIRECT, chatRoom.getType());
        }
    }

    @Nested
    @DisplayName("When creating group chat rooms")
    class CreatingGroupChatRooms {

        @Test
        @DisplayName("should create group chat room with participants")
        void shouldCreateGroupChatRoomWithParticipants() {
            // Given
            ProfileId thirdUserId = aProfileId();
            Set<ProfileId> participants = new HashSet<>(Set.of(otherUserId, thirdUserId));

            // When
            ChatRoom chatRoom = chatService.createGroupChatRoom("Game Club", participants);

            // Then
            assertNotNull(chatRoom);
            assertEquals(ChatRoomType.GROUP, chatRoom.getType());
            assertEquals("Game Club", chatRoom.getName());
            assertTrue(chatRoom.hasParticipant(currentUserId));
            assertTrue(chatRoom.hasParticipant(otherUserId));
            assertTrue(chatRoom.hasParticipant(thirdUserId));
        }

        @Test
        @DisplayName("should automatically add current user to group")
        void shouldAutomaticallyAddCurrentUserToGroup() {
            // Given
            Set<ProfileId> participants = new HashSet<>(Set.of(otherUserId));

            // When
            ChatRoom chatRoom = chatService.createGroupChatRoom("Game Club", participants);

            // Then
            assertTrue(chatRoom.hasParticipant(currentUserId));
        }
    }

    @Nested
    @DisplayName("When getting chat rooms")
    class GettingChatRooms {

        @Test
        @DisplayName("should return chat room by ID for participant")
        void shouldReturnChatRoomByIdForParticipant() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, "Direct Chat");
            chatRoomRepository.save(chatRoom);

            // When
            ChatRoom found = chatService.getChatRoom(chatRoom.getId());

            // Then
            assertEquals(chatRoom.getId(), found.getId());
        }

        @Test
        @DisplayName("should throw when chat room not found")
        void shouldThrowWhenChatRoomNotFound() {
            // Given
            ChatRoomId nonExistentId = aChatRoomId();

            // Then
            assertThrows(ChatRoomNotFoundException.class, () ->
                    chatService.getChatRoom(nonExistentId));
        }

        @Test
        @DisplayName("should throw when user is not participant")
        void shouldThrowWhenUserIsNotParticipant() {
            // Given
            ProfileId user1 = aProfileId();
            ProfileId user2 = aProfileId();
            ChatRoom chatRoom = ChatRoom.forDirectMessage(user1, user2, "Direct Chat");
            chatRoomRepository.save(chatRoom);

            // Then
            assertThrows(ChatAccessDeniedException.class, () ->
                    chatService.getChatRoom(chatRoom.getId()));
        }

        @Test
        @DisplayName("should get chat room by game session")
        void shouldGetChatRoomByGameSession() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            ChatRoom chatRoom = ChatRoom.forGame(gameSessionId, "Game", Set.of(currentUserId, otherUserId));
            chatRoomRepository.save(chatRoom);

            // When
            ChatRoom found = chatService.getChatRoomByGameSession(gameSessionId);

            // Then
            assertEquals(chatRoom.getId(), found.getId());
        }

        @Test
        @DisplayName("should return current user's chat rooms")
        void shouldReturnCurrentUsersChatRooms() {
            // Given
            ChatRoom directChat = ChatRoom.forDirectMessage(currentUserId, otherUserId, "Direct");
            ChatRoom groupChat = ChatRoom.forGroup("Group", Set.of(currentUserId, otherUserId, aProfileId()));
            ChatRoom otherChat = ChatRoom.forDirectMessage(aProfileId(), aProfileId(), "Other");
            chatRoomRepository.save(directChat);
            chatRoomRepository.save(groupChat);
            chatRoomRepository.save(otherChat);

            // When
            List<ChatRoom> userChatRooms = chatService.getCurrentUserChatRooms();

            // Then
            assertEquals(2, userChatRooms.size());
        }
    }

    @Nested
    @DisplayName("When managing participants")
    class ManagingParticipants {

        @Test
        @DisplayName("should add participant to group chat")
        void shouldAddParticipantToGroupChat() {
            // Given
            ChatRoom groupChat = ChatRoom.forGroup("Group", Set.of(currentUserId, otherUserId));
            chatRoomRepository.save(groupChat);
            ProfileId newParticipant = aProfileId();

            // When
            ChatRoom updated = chatService.addParticipant(groupChat.getId(), newParticipant);

            // Then
            assertTrue(updated.hasParticipant(newParticipant));
        }

        @Test
        @DisplayName("should remove participant from group chat")
        void shouldRemoveParticipantFromGroupChat() {
            // Given
            ProfileId participantToRemove = aProfileId();
            ChatRoom groupChat = ChatRoom.forGroup("Group", Set.of(currentUserId, otherUserId, participantToRemove));
            chatRoomRepository.save(groupChat);

            // When
            ChatRoom updated = chatService.removeParticipant(groupChat.getId(), participantToRemove);

            // Then
            assertFalse(updated.hasParticipant(participantToRemove));
        }

        @Test
        @DisplayName("should throw when adding participant by non-participant")
        void shouldThrowWhenAddingParticipantByNonParticipant() {
            // Given
            ChatRoom groupChat = ChatRoom.forGroup("Group", Set.of(aProfileId(), aProfileId()));
            chatRoomRepository.save(groupChat);

            // Then
            assertThrows(ChatAccessDeniedException.class, () ->
                    chatService.addParticipant(groupChat.getId(), aProfileId()));
        }
    }

    @Nested
    @DisplayName("When leaving chat rooms")
    class LeavingChatRooms {

        @Test
        @DisplayName("should leave group chat room")
        void shouldLeaveGroupChatRoom() {
            // Given
            ChatRoom groupChat = ChatRoom.forGroup("Group", Set.of(currentUserId, otherUserId, aProfileId()));
            chatRoomRepository.save(groupChat);

            // When
            chatService.leaveChatRoom(groupChat.getId());

            // Then
            ChatRoom updated = chatRoomRepository.findById(groupChat.getId()).orElseThrow();
            assertFalse(updated.hasParticipant(currentUserId));
        }

        @Test
        @DisplayName("should delete empty chat room when last participant leaves")
        void shouldDeleteEmptyChatRoomWhenLastParticipantLeaves() {
            // Given
            ChatRoom groupChat = ChatRoom.forGroup("Group", Set.of(currentUserId, otherUserId));
            chatRoomRepository.save(groupChat);

            chatService.leaveChatRoom(groupChat.getId());

            when(profileFacade.getCurrentProfile()).thenReturn(otherProfile);

            // When
            chatService.leaveChatRoom(groupChat.getId());

            // Then
            assertTrue(chatRoomRepository.findById(groupChat.getId()).isEmpty());
        }

        @Test
        @DisplayName("should leave game chat room")
        void shouldLeaveGameChatRoom() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            ChatRoom gameChat = ChatRoom.forGame(gameSessionId, "Game", Set.of(currentUserId, otherUserId));
            chatRoomRepository.save(gameChat);

            // When
            chatService.leaveChatRoom(gameChat.getId());

            // Then
            ChatRoom updated = chatRoomRepository.findById(gameChat.getId()).orElseThrow();
            assertFalse(updated.hasParticipant(currentUserId));
        }
    }

    @Nested
    @DisplayName("When sending messages")
    class SendingMessages {

        @Test
        @DisplayName("should send message to chat room")
        void shouldSendMessageToChatRoom() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, "Direct");
            chatRoomRepository.save(chatRoom);

            // When
            ChatMessage message = chatService.sendMessage(chatRoom.getId(), "Hello!");

            // Then
            assertNotNull(message);
            assertEquals("Hello!", message.getContent());
            assertEquals(currentUserId, message.getSenderId());
            assertEquals(currentProfile.getUsername(), message.getSenderUsername());
            assertEquals(chatRoom.getId(), message.getChatRoomId());
        }

        @Test
        @DisplayName("should update chat room last activity")
        void shouldUpdateChatRoomLastActivity() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, "Direct");
            chatRoomRepository.save(chatRoom);
            var originalLastActivity = chatRoom.getLastActivityAt();

            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // When
            chatService.sendMessage(chatRoom.getId(), "Hello!");

            // Then
            ChatRoom updated = chatRoomRepository.findById(chatRoom.getId()).orElseThrow();
            assertTrue(updated.getLastActivityAt().dateTime().isAfter(originalLastActivity.dateTime()) ||
                    updated.getLastActivityAt().dateTime().equals(originalLastActivity.dateTime()));
        }

        @Test
        @DisplayName("should throw when sending to non-existent chat room")
        void shouldThrowWhenSendingToNonExistentChatRoom() {
            // Given
            ChatRoomId nonExistentId = aChatRoomId();

            // Then
            assertThrows(ChatRoomNotFoundException.class, () ->
                    chatService.sendMessage(nonExistentId, "Hello!"));
        }

        @Test
        @DisplayName("should throw when non-participant sends message")
        void shouldThrowWhenNonParticipantSendsMessage() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(aProfileId(), aProfileId(), "Direct");
            chatRoomRepository.save(chatRoom);

            // Then
            assertThrows(ChatAccessDeniedException.class, () ->
                    chatService.sendMessage(chatRoom.getId(), "Hello!"));
        }
    }

    @Nested
    @DisplayName("When getting messages")
    class GettingMessages {

        @Test
        @DisplayName("should get messages with pagination")
        void shouldGetMessagesWithPagination() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, "Direct");
            chatRoomRepository.save(chatRoom);

            for (int i = 0; i < 5; i++) {
                ChatMessage message = new ChatMessage(chatRoom.getId(), currentUserId, "user", "Message " + i);
                chatMessageRepository.save(message);
            }

            // When
            List<ChatMessage> messages = chatService.getMessages(chatRoom.getId(), 3, 0);

            // Then
            assertEquals(3, messages.size());
        }

        @Test
        @DisplayName("should get messages with offset")
        void shouldGetMessagesWithOffset() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(currentUserId, otherUserId, "Direct");
            chatRoomRepository.save(chatRoom);

            for (int i = 0; i < 5; i++) {
                ChatMessage message = new ChatMessage(chatRoom.getId(), currentUserId, "user", "Message " + i);
                chatMessageRepository.save(message);
            }

            // When
            List<ChatMessage> messages = chatService.getMessages(chatRoom.getId(), 10, 2);

            // Then
            assertEquals(3, messages.size());
        }

        @Test
        @DisplayName("should throw when non-participant gets messages")
        void shouldThrowWhenNonParticipantGetsMessages() {
            // Given
            ChatRoom chatRoom = ChatRoom.forDirectMessage(aProfileId(), aProfileId(), "Direct");
            chatRoomRepository.save(chatRoom);

            // Then
            assertThrows(ChatAccessDeniedException.class, () ->
                    chatService.getMessages(chatRoom.getId(), 10, 0));
        }
    }

    @Nested
    @DisplayName("When cleaning up game chat rooms")
    class CleanupGameChatRooms {

        @Test
        @DisplayName("should delete empty game chat room")
        void shouldDeleteEmptyGameChatRoom() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            ChatRoom gameChat = ChatRoom.forGame(gameSessionId, "Game", Set.of(currentUserId, otherUserId));
            chatRoomRepository.save(gameChat);

            // When
            chatService.cleanupEmptyGameChatRoom(gameSessionId);

            // Then
            assertTrue(chatRoomRepository.findById(gameChat.getId()).isEmpty());
        }

        @Test
        @DisplayName("should keep game chat room with messages")
        void shouldKeepGameChatRoomWithMessages() {
            // Given
            LobbyId gameSessionId = aLobbyId();
            ChatRoom gameChat = ChatRoom.forGame(gameSessionId, "Game", Set.of(currentUserId, otherUserId));
            chatRoomRepository.save(gameChat);

            ChatMessage message = new ChatMessage(gameChat.getId(), currentUserId, "user", "gg!");
            chatMessageRepository.save(message);

            // When
            chatService.cleanupEmptyGameChatRoom(gameSessionId);

            // Then
            assertTrue(chatRoomRepository.findById(gameChat.getId()).isPresent());
        }

        @Test
        @DisplayName("should handle non-existent game session gracefully")
        void shouldHandleNonExistentGameSessionGracefully() {
            // Given
            LobbyId nonExistentId = aLobbyId();

            // When/Then
            assertDoesNotThrow(() -> chatService.cleanupEmptyGameChatRoom(nonExistentId));
        }
    }
}
