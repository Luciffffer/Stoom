package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ConversationTest {

    private UserId userA;
    private UserId userB;
    private UserId userC;
    private UserId userD;

    @BeforeEach
    void setUp() {
        userA = UserId.create();
        userB = UserId.create();
        userC = UserId.create();
        userD = UserId.create();
    }

    @Nested
    class CreateDirectMessageTests {

        @Test
        void createDirectMessageShouldCreateValidConversation() {
            // Act
            Conversation conversation = Conversation.createDirectMessage(userA, userB);

            // Assert
            assertNotNull(conversation.getId());
            assertEquals(ConversationType.DIRECT, conversation.getType());
            assertEquals(2, conversation.getParticipants().size());
            assertTrue(conversation.getParticipants().contains(userA));
            assertTrue(conversation.getParticipants().contains(userB));
            assertNotNull(conversation.getCreated());
        }

        @Test
        void createDirectMessageShouldThrowWhenUserAIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createDirectMessage(null, userB)
            );
        }

        @Test
        void createDirectMessageShouldThrowWhenUserBIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createDirectMessage(userA, null)
            );
        }

        @Test
        void createDirectMessageShouldThrowWhenUsersAreTheSame() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createDirectMessage(userA, userA)
            );
        }
    }

    @Nested
    class CreateGroupChatTests {

        @Test
        void createGroupChatShouldCreateValidConversationWithThreeUsers() {
            // Arrange
            List<UserId> participants = List.of(userA, userB, userC);

            // Act
            Conversation conversation = Conversation.createGroupChat(participants, null);

            // Assert
            assertNotNull(conversation.getId());
            assertEquals(ConversationType.GROUP, conversation.getType());
            assertEquals(3, conversation.getParticipants().size());
            assertTrue(conversation.getParticipants().containsAll(participants));
            assertNotNull(conversation.getCreated());
        }

        @Test
        void createGroupChatShouldThrowWhenParticipantsIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createGroupChat(null, null)
            );
        }

        @Test
        void createGroupChatShouldThrowWhenParticipantsIsEmpty() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createGroupChat(Collections.emptyList(), null)
            );
        }

        @Test
        void createGroupChatShouldThrowWhenParticipantsHasDuplicates() {
            // Arrange
            List<UserId> participantsWithDuplicates = List.of(userA, userB, userB, userC);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createGroupChat(participantsWithDuplicates, null)
            );
        }

        @Test
        void createGroupChatShouldThrowWhenParticipantsHasNoUsers() {
            // Arrange
            List<UserId> participants = List.of();

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> Conversation.createGroupChat(participants, null)
            );
        }
    }

    @Nested
    class ConstructorValidationTests {

        private final ConversationId convoId = ConversationId.create();
        private final LocalDateTime now = LocalDateTime.now();

        @Test
        void constructorShouldThrowWhenParticipantsListIsNull() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Conversation(convoId, null, ConversationType.GROUP, now, null)
            );
        }

        @Test
        void constructorShouldThrowWhenParticipantsListIsEmpty() {
            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Conversation(convoId, Collections.emptyList(), ConversationType.GROUP, now, null)
            );
        }

        @Test
        void constructorShouldThrowWhenParticipantsListHasDuplicates() {
            // Arrange
            List<UserId> participantsWithDuplicates = List.of(userA, userB, userA);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Conversation(convoId, participantsWithDuplicates, ConversationType.GROUP, now, null)
            );
        }

        @Test
        void constructorShouldPassForValidDirectMessage() {
            // Arrange
            List<UserId> participants = List.of(userA, userB);

            // Act
            Conversation conversation =
                    new Conversation(convoId, participants, ConversationType.DIRECT, now, null);

            // Assert
            assertNotNull(conversation);
            assertEquals(ConversationType.DIRECT, conversation.getType());
        }

        @Test
        void constructorShouldThrowForDirectMessageWithOneParticipant() {
            // Arrange
            List<UserId> participants = List.of(userA);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Conversation(convoId, participants, ConversationType.DIRECT, now, null)
            );
        }

        @Test
        void constructorShouldThrowForDirectMessageWithThreeParticipants() {
            // Arrange
            List<UserId> participants = List.of(userA, userB, userC);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Conversation(convoId, participants, ConversationType.DIRECT, now, null)
            );
        }

        @Test
        void constructorShouldPassForValidGroupChatWithThreeParticipants() {
            // Arrange
            List<UserId> participants = List.of(userA, userB, userC);

            // Act
            Conversation conversation =
                    new Conversation(convoId, participants, ConversationType.GROUP, now, null);

            // Assert
            assertNotNull(conversation);
            assertEquals(ConversationType.GROUP, conversation.getType());
        }

        @Test
        void constructorShouldThrowForGroupChatWithNoParticipants() {
            // Arrange
            List<UserId> participants = List.of();

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> new Conversation(convoId, participants, ConversationType.GROUP, now, null)
            );
        }
    }

    @Nested
    class RemoveParticipantTests {

        @Test
        void removeParticipantShouldRemoveUserFromGroup() {
            // Arrange
            Conversation conversation =
                    Conversation.createGroupChat(
                            List.of(userA, userB, userC), null);

            // Act
            conversation.removeParticipant(userB);

            // Assert
            assertFalse(conversation.isParticipant(userB));
            assertEquals(2, conversation.getParticipants().size());
        }

        @Test
        void removeParticipantShouldThrowWhenUserNotParticipant() {
            // Arrange
            Conversation conversation =
                    Conversation.createGroupChat(
                            List.of(userA, userB), null);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> conversation.removeParticipant(userC));
        }

        @Test
        void removeParticipantShouldThrowForDirectConversation() {
            // Arrange
            Conversation conversation =
                    Conversation.createDirectMessage(userA, userB);

            // Act + Assert
            assertThrows(UnsupportedOperationException.class,
                    () -> conversation.removeParticipant(userA));
        }

        @Test
        void removeParticipantShouldAllowRemovingLastUser() {
            // Arrange
            Conversation conversation =
                    Conversation.createGroupChat(List.of(userA), null);

            // Act
            conversation.removeParticipant(userA);

            // Assert
            assertTrue(conversation.getParticipants().isEmpty());
        }
    }


    @Nested
    class UtilityMethodTests {

        @Test
        void isParticipantShouldReturnTrueForExistingParticipant() {
            // Arrange
            Conversation conversation = Conversation.createDirectMessage(userA, userB);

            // Act + Assert
            assertTrue(conversation.isParticipant(userA));
            assertTrue(conversation.isParticipant(userB));
        }

        @Test
        void isParticipantShouldReturnFalseForNonParticipant() {
            // Arrange
            Conversation conversation = Conversation.createDirectMessage(userA, userB);
            UserId nonParticipant = UserId.create();

            // Act + Assert
            assertFalse(conversation.isParticipant(nonParticipant));
        }


    }
}