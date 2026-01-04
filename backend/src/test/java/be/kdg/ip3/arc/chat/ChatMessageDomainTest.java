package be.kdg.ip3.arc.chat;

import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.profile.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.arc.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ChatMessage Domain")
class ChatMessageDomainTest {

    private ChatRoomId chatRoomId;
    private ProfileId senderId;
    private String senderUsername;

    @BeforeEach
    void setUp() {
        chatRoomId = ChatRoomId.generate();
        senderId = aProfileId();
        senderUsername = "testuser";
    }

    @Nested
    @DisplayName("When creating a chat message")
    class MessageCreation {

        @Test
        @DisplayName("should create message with valid parameters")
        void shouldCreateMessageWithValidParameters() {
            // When
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello, world!");

            // Then
            assertAll("message creation",
                    () -> assertNotNull(message.getId()),
                    () -> assertEquals(chatRoomId, message.getChatRoomId()),
                    () -> assertEquals(senderId, message.getSenderId()),
                    () -> assertEquals(senderUsername, message.getSenderUsername()),
                    () -> assertEquals("Hello, world!", message.getContent()),
                    () -> assertNotNull(message.getSentAt()),
                    () -> assertFalse(message.isEdited()),
                    () -> assertNull(message.getEditedAt()),
                    () -> assertTrue(message.isSentBy(senderId)),
                    () -> assertTrue(message.canBeDeletedBy(senderId))
            );
        }

        @Test
        @DisplayName("should trim content whitespace")
        void shouldTrimContentWhitespace() {
            // When
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "  Hello!  ");

            // Then
            assertEquals("Hello!", message.getContent());
        }

        @Test
        @DisplayName("should reject null chat room ID")
        void shouldRejectNullChatRoomId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatMessage(null, senderId, senderUsername, "Hello"));
        }

        @Test
        @DisplayName("should reject null sender ID")
        void shouldRejectNullSenderId() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatMessage(chatRoomId, ProfileId.of(""), senderUsername, "Hello"));
        }

        @Test
        @DisplayName("should reject blank sender username")
        void shouldRejectBlankSenderUsername() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatMessage(chatRoomId, senderId, "  ", "Hello"));
        }

        @Test
        @DisplayName("should reject null content")
        void shouldRejectNullContent() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatMessage(chatRoomId, senderId, senderUsername, null));
        }

        @Test
        @DisplayName("should reject blank content")
        void shouldRejectBlankContent() {
            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatMessage(chatRoomId, senderId, senderUsername, "   "));
        }

        @Test
        @DisplayName("should reject content exceeding max length")
        void shouldRejectContentExceedingMaxLength() {
            // Given
            String longContent = "A".repeat(2001);

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    new ChatMessage(chatRoomId, senderId, senderUsername, longContent));
        }

        @Test
        @DisplayName("should accept content at max length")
        void shouldAcceptContentAtMaxLength() {
            // Given
            String maxContent = "A".repeat(2000);

            // When
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, maxContent);

            // Then
            assertEquals(2000, message.getContent().length());
        }
    }

    @Nested
    @DisplayName("When editing a message")
    class MessageEditing {

        @Test
        @DisplayName("should edit message by sender")
        void shouldEditMessageBySender() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Original");

            // When
            message.edit("Updated content", senderId);

            // Then
            assertAll("edited message",
                    () -> assertEquals("Updated content", message.getContent()),
                    () -> assertTrue(message.isEdited()),
                    () -> assertNotNull(message.getEditedAt())
            );
        }

        @Test
        @DisplayName("should trim edited content")
        void shouldTrimEditedContent() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Original");

            // When
            message.edit("  Updated  ", senderId);

            // Then
            assertEquals("Updated", message.getContent());
        }

        @Test
        @DisplayName("should reject edit by non-sender")
        void shouldRejectEditByNonSender() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Original");
            ProfileId otherUser = aProfileId();

            // Then
            assertThrows(IllegalStateException.class, () ->
                    message.edit("Hacked!", otherUser));
        }

        @Test
        @DisplayName("should reject edit with empty content")
        void shouldRejectEditWithEmptyContent() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Original");

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    message.edit("   ", senderId));
        }

        @Test
        @DisplayName("should reject edit with content exceeding max length")
        void shouldRejectEditWithContentExceedingMaxLength() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Original");
            String longContent = "A".repeat(2001);

            // Then
            assertThrows(IllegalArgumentException.class, () ->
                    message.edit(longContent, senderId));
        }
    }

    @Nested
    @DisplayName("When checking message permissions")
    class MessagePermissions {

        @Test
        @DisplayName("should identify message sent by sender")
        void shouldIdentifyMessageSentBySender() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello");

            // Then
            assertTrue(message.isSentBy(senderId));
            assertFalse(message.isSentBy(aProfileId()));
        }

        @Test
        @DisplayName("should allow deletion by sender")
        void shouldAllowDeletionBySender() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello");

            // Then
            assertTrue(message.canBeDeletedBy(senderId));
        }

        @Test
        @DisplayName("should not allow deletion by non-sender")
        void shouldNotAllowDeletionByNonSender() {
            // Given
            ChatMessage message = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello");
            ProfileId otherUser = aProfileId();

            // Then
            assertFalse(message.canBeDeletedBy(otherUser));
        }
    }

    @Nested
    @DisplayName("When checking message equality")
    class MessageEquality {

        @Test
        @DisplayName("should be equal when IDs match")
        void shouldBeEqualWhenIdsMatch() {
            // Given
            ChatMessage message1 = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello");
            ChatMessage message2 = ChatMessage.reconstruct(
                    message1.getId(),
                    message1.getChatRoomId(),
                    message1.getSenderId(),
                    message1.getSenderUsername(),
                    message1.getContent(),
                    message1.getSentAt(),
                    message1.isEdited(),
                    message1.getEditedAt()
            );

            // Then
            assertEquals(message1, message2);
            assertEquals(message1.hashCode(), message2.hashCode());
        }

        @Test
        @DisplayName("should not be equal when IDs differ")
        void shouldNotBeEqualWhenIdsDiffer() {
            // Given
            ChatMessage message1 = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello");
            ChatMessage message2 = new ChatMessage(chatRoomId, senderId, senderUsername, "Hello");

            // Then
            assertNotEquals(message1, message2);
        }
    }

    @Nested
    @DisplayName("When reconstructing a message")
    class MessageReconstruction {

        @Test
        @DisplayName("should reconstruct message with all fields")
        void shouldReconstructMessageWithAllFields() {
            // Given
            ChatMessage original = new ChatMessage(chatRoomId, senderId, senderUsername, "Original");
            original.edit("Edited", senderId);

            // When
            ChatMessage reconstructed = ChatMessage.reconstruct(
                    original.getId(),
                    original.getChatRoomId(),
                    original.getSenderId(),
                    original.getSenderUsername(),
                    original.getContent(),
                    original.getSentAt(),
                    original.isEdited(),
                    original.getEditedAt()
            );

            // Then
            assertAll("reconstructed message",
                    () -> assertEquals(original.getId(), reconstructed.getId()),
                    () -> assertEquals(original.getChatRoomId(), reconstructed.getChatRoomId()),
                    () -> assertEquals(original.getSenderId(), reconstructed.getSenderId()),
                    () -> assertEquals(original.getSenderUsername(), reconstructed.getSenderUsername()),
                    () -> assertEquals(original.getContent(), reconstructed.getContent()),
                    () -> assertEquals(original.getSentAt(), reconstructed.getSentAt()),
                    () -> assertEquals(original.isEdited(), reconstructed.isEdited()),
                    () -> assertEquals(original.getEditedAt(), reconstructed.getEditedAt())
            );
        }
    }
}
