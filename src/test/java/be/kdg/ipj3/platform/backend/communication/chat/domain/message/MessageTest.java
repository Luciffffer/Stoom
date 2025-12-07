package be.kdg.ipj3.platform.backend.communication.chat.domain.message;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    private UserId sender;
    private ConversationId conversationId;
    private final String validContent = "Hello, world!";

    @BeforeEach
    void setUp() {
        sender = UserId.create();
        conversationId = ConversationId.create();
    }

    @Nested
    class CreateTests {
        @Test
        void createShouldCreateValidMessageWithCurrentTimestamp() {
            // Arrange
            LocalDateTime beforeCreation = LocalDateTime.now().minusSeconds(1);

            // Act
            Message message = Message.create(validContent, sender, conversationId);

            // Assert
            assertNotNull(message.getId());
            assertEquals(conversationId, message.getConversationId());
            assertEquals(sender, message.getSenderId());
            assertEquals(validContent, message.getContent());
            assertNotNull(message.getSentAt());
            assertTrue(message.getSentAt().isAfter(beforeCreation));
        }

        @Test
        void createShouldThrowWhenContentIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Message.create(null, sender, conversationId)
            );
        }

        @Test
        void createShouldThrowWhenContentIsBlank() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Message.create("   ", sender, conversationId)
            );
        }

        @Test
        void createShouldThrowWhenSenderIdIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Message.create(validContent, null, conversationId)
            );
        }

        @Test
        void createShouldThrowWhenConversationIdIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Message.create(validContent, sender, null)
            );
        }
    }

    @Nested
    class ConstructorValidationTests {
        private final MessageId messageId = MessageId.create();
        private final LocalDateTime sentAt = LocalDateTime.now();

        @Test
        void constructorShouldPassForValidArguments() {
            // Act
            Message message = new Message(messageId, conversationId, sender, validContent, sentAt);

            // Assert
            assertNotNull(message);
            assertEquals(messageId, message.getId());
        }

        @Test
        void constructorShouldThrowWhenMessageIdIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Message(null, conversationId, sender, validContent, sentAt)
            );
        }

        @Test
        void constructorShouldThrowWhenConversationIdIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Message(messageId, null, sender, validContent, sentAt)
            );
        }

        @Test
        void constructorShouldThrowWhenSenderIdIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Message(messageId, conversationId, null, validContent, sentAt)
            );
        }

        @Test
        void constructorShouldThrowWhenContentIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Message(messageId, conversationId, sender, null, sentAt)
            );
        }

        @Test
        void constructorShouldThrowWhenContentIsBlank() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Message(messageId, conversationId, sender, "  ", sentAt)
            );
        }

        @Test
        void constructorShouldThrowWhenSentAtIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Message(messageId, conversationId, sender, validContent, null)
            );
        }
    }
}